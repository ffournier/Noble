#include "NobleEngineBridge.h"

#include <algorithm>
#include <cctype>

#if NOBLE_LADYBIRD_ENABLED
#include <LibWebView/ViewImplementation.h>
#include <LibWebView/ContentBlocking.h>
#include <LibURL/URL.h>
#endif

namespace noble {

NobleEngineBridge& NobleEngineBridge::instance() {
    static NobleEngineBridge bridge;
    return bridge;
}

NobleEngineBridge::NobleEngineBridge() {
    init_default_filter_rules();
}

EngineInfo NobleEngineBridge::info() const {
#if NOBLE_LADYBIRD_ENABLED
    return EngineInfo{
        true,
        "Ladybird (LibWeb / LibWebView)",
        "0.1.0-android",
        "C++23 + Rust + JNI"
    };
#else
    return EngineInfo{
        false,
        "Noble Native Core (Ladybird JNI Contract)",
        "1.0.0-bridge",
        "C++20 JNI + System WebView Surface"
    };
#endif
}

void NobleEngineBridge::init_default_filter_rules() {
    // Curated high-signal tracker, ad-network, and telemetry domains (Brave-inspired Shields baseline).
    static const char* kDomains[] = {
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "google-analytics.com",
        "googletagmanager.com",
        "googletagservices.com",
        "adservice.google.com",
        "pagead2.googlesyndication.com",
        "facebook.net",
        "connect.facebook.net",
        "pixel.facebook.com",
        "an.facebook.com",
        "ads.twitter.com",
        "analytics.twitter.com",
        "ads-api.twitter.com",
        "ads.linkedin.com",
        "px.ads.linkedin.com",
        "bat.bing.com",
        "adnxs.com",
        "criteo.com",
        "criteo.net",
        "outbrain.com",
        "taboola.com",
        "scorecardresearch.com",
        "quantserve.com",
        "rubiconproject.com",
        "pubmatic.com",
        "openx.net",
        "casalemedia.com",
        "amazon-adsystem.com",
        "advertising.com",
        "adroll.com",
        "hotjar.com",
        "mixpanel.com",
        "segment.io",
        "segment.com",
        "amplitude.com",
        "sentry.io",
        "bugsnag.com",
        "newrelic.com",
        "nr-data.net",
        "clarity.ms",
        "mc.yandex.ru",
        "app-measurement.com",
        "branch.io",
        "appsflyer.com",
        "adjust.com",
        "moatads.com",
        "doubleverify.com",
        "omtrdc.net",
        "demdex.net",
        "krxd.net",
        "bluekai.com",
        "chartbeat.com",
        "kissmetrics.com"
    };
    for (const char* d : kDomains) {
        blocked_domains_.emplace(d);
    }

    blocked_path_tokens_ = {
        "/pagead/",
        "/ads/ga-audiences",
        "/gtag/js",
        "/fbevents.js",
        "/pixel?",
        "/collect?v=",
        "/beacon?",
        "/adserver/",
        "/prebid"
    };
}

int64_t NobleEngineBridge::create_tab(int64_t tab_id) {
    std::lock_guard<std::mutex> lock(mutex_);
    TabNativeState state;
    state.tab_id = tab_id;
    tabs_[tab_id] = std::move(state);
    return tab_id;
}

void NobleEngineBridge::destroy_tab(int64_t tab_id) {
    std::lock_guard<std::mutex> lock(mutex_);
    tabs_.erase(tab_id);
}

void NobleEngineBridge::set_shields(
    int64_t tab_id,
    bool enabled,
    bool block_trackers,
    bool upgrade_https,
    bool block_scripts,
    bool block_fingerprinting
) {
    std::lock_guard<std::mutex> lock(mutex_);
    auto& state = tabs_[tab_id];
    state.tab_id = tab_id;
    state.shields_enabled = enabled;
    state.block_trackers = block_trackers;
    state.upgrade_https = upgrade_https;
    state.block_scripts = block_scripts;
    state.block_fingerprinting = block_fingerprinting;
}

std::string NobleEngineBridge::extract_host(const std::string& url) {
    auto scheme_pos = url.find("://");
    size_t start = (scheme_pos == std::string::npos) ? 0 : scheme_pos + 3;
    size_t end = url.find_first_of("/:?#", start);
    std::string host = (end == std::string::npos) ? url.substr(start) : url.substr(start, end - start);
    auto at_pos = host.rfind('@');
    if (at_pos != std::string::npos) {
        host = host.substr(at_pos + 1);
    }
    auto port_pos = host.find(':');
    if (port_pos != std::string::npos) {
        host = host.substr(0, port_pos);
    }
    std::transform(host.begin(), host.end(), host.begin(), [](unsigned char c) {
        return static_cast<char>(std::tolower(c));
    });
    return host;
}

bool NobleEngineBridge::host_matches_rule(const std::string& host, const std::string& rule) {
    if (host == rule) return true;
    if (host.size() > rule.size() + 1) {
        size_t offset = host.size() - rule.size();
        if (host[offset - 1] == '.' && host.compare(offset, rule.size(), rule) == 0) {
            return true;
        }
    }
    return false;
}

bool NobleEngineBridge::should_block_request(
    int64_t tab_id,
    const std::string& request_url,
    const std::string& page_host
) {
    std::lock_guard<std::mutex> lock(mutex_);
    auto it = tabs_.find(tab_id);
    if (it != tabs_.end()) {
        if (!it->second.shields_enabled || !it->second.block_trackers) {
            return false;
        }
    }

    const std::string req_host = extract_host(request_url);
    if (req_host.empty()) return false;

    // Never block first-party host directly
    if (!page_host.empty() && host_matches_rule(req_host, page_host)) {
        return false;
    }

    bool matched = false;
    for (const auto& rule : blocked_domains_) {
        if (host_matches_rule(req_host, rule)) {
            matched = true;
            break;
        }
    }

    if (!matched) {
        std::string lower_url = request_url;
        std::transform(lower_url.begin(), lower_url.end(), lower_url.begin(), [](unsigned char c) {
            return static_cast<char>(std::tolower(c));
        });
        for (const auto& token : blocked_path_tokens_) {
            if (lower_url.find(token) != std::string::npos) {
                matched = true;
                break;
            }
        }
    }

    if (matched) {
        if (it != tabs_.end()) {
            it->second.blocked_count++;
        }
        total_blocked_++;
    }
    return matched;
}

std::string NobleEngineBridge::maybe_upgrade_https(int64_t tab_id, const std::string& url) const {
    std::lock_guard<std::mutex> lock(mutex_);
    auto it = tabs_.find(tab_id);
    if (it != tabs_.end()) {
        if (!it->second.shields_enabled || !it->second.upgrade_https) {
            return url;
        }
    }
    if (url.rfind("http://", 0) == 0) {
        std::string host = extract_host(url);
        // Skip local/private hosts
        if (host == "localhost" || host == "127.0.0.1" || host.rfind("192.168.", 0) == 0 || host.rfind("10.", 0) == 0) {
            return url;
        }
        return "https://" + url.substr(7);
    }
    return url;
}

int64_t NobleEngineBridge::tab_blocked_count(int64_t tab_id) const {
    std::lock_guard<std::mutex> lock(mutex_);
    auto it = tabs_.find(tab_id);
    return (it != tabs_.end()) ? it->second.blocked_count : 0;
}

int64_t NobleEngineBridge::total_blocked_count() const {
    std::lock_guard<std::mutex> lock(mutex_);
    return total_blocked_;
}

void NobleEngineBridge::reset_tab_blocked_count(int64_t tab_id) {
    std::lock_guard<std::mutex> lock(mutex_);
    auto it = tabs_.find(tab_id);
    if (it != tabs_.end()) {
        it->second.blocked_count = 0;
    }
}

void NobleEngineBridge::on_navigation_committed(
    int64_t tab_id,
    const std::string& url,
    const std::string& title
) {
    std::lock_guard<std::mutex> lock(mutex_);
    auto& state = tabs_[tab_id];
    state.tab_id = tab_id;
    state.current_url = url;
    state.title = title;
}

} // namespace noble
