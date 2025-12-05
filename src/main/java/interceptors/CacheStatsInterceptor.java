package interceptors;

import db.HibernateUtil;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import utils.CacheLogConfig;

import javax.inject.Inject;
import javax.interceptor.AroundInvoke;
import javax.interceptor.Interceptor;
import javax.interceptor.InvocationContext;
import java.util.logging.Logger;

@LogCache
@Interceptor
public class CacheStatsInterceptor {

    private static final Logger LOG = Logger.getLogger(CacheStatsInterceptor.class.getName());

    @Inject
    private CacheLogConfig config;

    @Inject
    private HibernateUtil hibernateUtil;

    @AroundInvoke
    public Object logStats(InvocationContext ctx) throws Exception {
        if (!config.isEnabled()) {
            return ctx.proceed();
        }

        SessionFactory sessionFactory = hibernateUtil.getSessionFactory();
        Statistics stats = sessionFactory.getStatistics();

        long hitsBefore   = stats.getSecondLevelCacheHitCount();
        long missesBefore = stats.getSecondLevelCacheMissCount();

        Object result = ctx.proceed();

        long hitsAfter   = stats.getSecondLevelCacheHitCount();
        long missesAfter = stats.getSecondLevelCacheMissCount();

        long hitsDelta   = hitsAfter - hitsBefore;
        long missesDelta = missesAfter - missesBefore;

        LOG.info(String.format(
                "[L2 Cache] %s: hits +%d, misses +%d (total hits=%d, misses=%d)",
                ctx.getMethod().getName(),
                hitsDelta, missesDelta,
                hitsAfter, missesAfter
        ));

        return result;

    }

}
