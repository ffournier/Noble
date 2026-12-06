#pragma once

#include <cstdint>
#include <mutex>
#include <string>
#include <unordered_map>
#include <unordered_set>
#include <vector>

namespace noble {

struct TabNativeState {
    int64_t tab_id = 0;
    std::string current_url;
    std::string title;
    int64_t blocked_count = 0;
    bool shields_enabled = true;
    bool block_trackers = true;
    bool upgrade_https = true;
    bool block_scripts = false;
    bool block_fingerprinting = true;
};

struct EngineInfo {
    bool ladybird_linked;
    std::string engine_name;
    std::string engine_version;
    std::string architecture;
};

class NobleEngineBridge {
public:
    static NobleEngineBridge& instance();

    EngineInfo info() const;

    int64_t create_tab(int64_t tab_id);
    void destroy_tab(int64_t tab_id);
    void set_shields(
        int64_t tab_id,
        bool enabled,
        bool block_trackers,
        bool upgrade_https,
        bool block_scripts,
        bool block_fingerprinting
    );

    // Returns true if the request URL should be blocked by Noble Shields.
    bool should_block_request(int64_t tab_id, const std::string& request_url, const std::string& page_host);
    // Returns upgraded https:// URL if applicable, otherwise original URL.
    std::string maybe_upgrade_https(int64_t tab_id, const std::string& url) const;

    int64_t tab_blocked_count(int64_t tab_id) const;
    int64_t total_blocked_count() const;
    void reset_tab_blocked_count(int64_t tab_id);

    void on_navigation_committed(int64_t tab_id, const std::string& url, const std::string& title);

private:
    NobleEngineBridge();
    void init_default_filter_rules();
    static std::string extract_host(const std::string& url);
    static bool host_matches_rule(const std::string& host, const std::string& rule);

    mutable std::mutex mutex_;
    std::unordered_map<int64_t, TabNativeState> tabs_;
    std::unordered_set<std::string> blocked_domains_;
    std::vector<std::string> blocked_path_tokens_;
    int64_t total_blocked_ = 0;
};

} // namespace noble
