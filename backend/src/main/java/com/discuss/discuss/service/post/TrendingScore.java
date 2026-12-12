package com.discuss.discuss.service.post;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import org.hibernate.query.common.TemporalUnit;
import org.hibernate.query.criteria.HibernateCriteriaBuilder;

import java.time.LocalDateTime;

/** Builds the Trending score in SQL so the database ranks the full result before pagination. */
final class TrendingScore {
    private static final double AGE_OFFSET_HOURS = 2.0;
    private static final double DECAY_EXPONENT = 1.5;
    private static final double SECONDS_PER_HOUR = 3600.0;

    private TrendingScore() {
    }

    static Expression<Double> expression(CriteriaBuilder cb, Expression<Long> netVotes,
                                         Expression<LocalDateTime> createdAt, LocalDateTime rankedAt) {
        HibernateCriteriaBuilder hibernate = (HibernateCriteriaBuilder) cb;
        Expression<Long> ageSeconds = hibernate.durationByUnit(
                TemporalUnit.SECOND, hibernate.durationBetween(cb.literal(rankedAt), createdAt));
        Expression<Double> ageHours = cb.toDouble(cb.quot(ageSeconds, SECONDS_PER_HOUR));
        Expression<Double> nonNegativeAge = cb.function("greatest", Double.class, ageHours, cb.literal(0.0));
        Expression<Double> decay = cb.function("power", Double.class,
                cb.sum(nonNegativeAge, AGE_OFFSET_HOURS), cb.literal(DECAY_EXPONENT));
        Expression<Long> engagement = cb.function("greatest", Long.class, netVotes, cb.literal(0L));
        return cb.toDouble(cb.quot(engagement, decay));
    }
}
