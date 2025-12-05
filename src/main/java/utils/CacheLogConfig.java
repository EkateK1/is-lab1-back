package utils;

import interceptors.LogCache;
import lombok.Getter;
import lombok.Setter;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
@Getter
@Setter
public class CacheLogConfig {
    private volatile boolean enabled = true;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
