package com.shipmonk.testingday.domain.exchangerates.persistence;

import com.shipmonk.testingday.domain.exchangerates.model.ExchangeRatesSnapshot;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

import static com.shipmonk.testingday.jooq.tables.ExchangeRate.EXCHANGE_RATE;
import static com.shipmonk.testingday.jooq.tables.ExchangeRateSnapshot.EXCHANGE_RATE_SNAPSHOT;

@Repository
public class ExchangeRatesRepository {
    private final DSLContext dsl;
    private final ExchangeRatesSnapshotRecordMapper exchangeRatesSnapshotRecordMapper;
    private final CurrencyRateRecordMapper currencyRateRecordMapper;
    private final Clock clock;

    public ExchangeRatesRepository(
        DSLContext dsl,
        ExchangeRatesSnapshotRecordMapper exchangeRatesSnapshotRecordMapper,
        CurrencyRateRecordMapper currencyRateRecordMapper,
        Clock clock
    ) {
        this.dsl = dsl;
        this.exchangeRatesSnapshotRecordMapper = exchangeRatesSnapshotRecordMapper;
        this.currencyRateRecordMapper = currencyRateRecordMapper;
        this.clock = clock;
    }

    @Transactional
    public void save(ExchangeRatesSnapshot exchangeRatesSnapshot) {
        var snapshotRecord = exchangeRatesSnapshotRecordMapper.toRecord(exchangeRatesSnapshot);
        int insertedSnapshots = dsl.insertInto(EXCHANGE_RATE_SNAPSHOT)
            .set(snapshotRecord)
            .onConflict(EXCHANGE_RATE_SNAPSHOT.RATE_DATE, EXCHANGE_RATE_SNAPSHOT.BASE_CURRENCY)
            .doNothing()
            .execute();

        if (insertedSnapshots == 0) {
            return;
        }

        var rateRecords = exchangeRatesSnapshot.rates().stream()
            .map(currencyRateRecordMapper::toRecord)
            .peek(rateRecord -> rateRecord.setSnapshotId(snapshotRecord.getId()))
            .toList();
        dsl.batchInsert(rateRecords).execute();
    }

    public ExchangeRatesSnapshot findByDate(LocalDate date, String baseCurrency) {
        var snapshotRecord = dsl.selectFrom(EXCHANGE_RATE_SNAPSHOT)
            .where(EXCHANGE_RATE_SNAPSHOT.RATE_DATE.eq(date))
            .and(EXCHANGE_RATE_SNAPSHOT.BASE_CURRENCY.eq(baseCurrency))
            .fetchOne();
        if (snapshotRecord == null) {
            return null;
        }
        if (snapshotRecord.getValidUntil() != null && snapshotRecord.getValidUntil().isBefore(clock.instant())) {
            dsl.deleteFrom(EXCHANGE_RATE_SNAPSHOT)
                .where(EXCHANGE_RATE_SNAPSHOT.BASE_CURRENCY.eq(baseCurrency))
                .and(EXCHANGE_RATE_SNAPSHOT.RATE_DATE.eq(date))
                .execute();
            return null;
        }

        var rates = dsl.selectFrom(EXCHANGE_RATE)
            .where(EXCHANGE_RATE.SNAPSHOT_ID.eq(snapshotRecord.getId()))
            .orderBy(EXCHANGE_RATE.CURRENCY.asc())
            .fetch();

        return exchangeRatesSnapshotRecordMapper.toDomain(snapshotRecord, rates);
    }
}
