package com.shipmonk.testingday.domain.exchangerates.persistence;

import com.shipmonk.testingday.domain.exchangerates.model.ExchangeRatesSnapshot;
import com.shipmonk.testingday.jooq.tables.records.ExchangeRateRecord;
import com.shipmonk.testingday.jooq.tables.records.ExchangeRateSnapshotRecord;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(uses = CurrencyRateRecordMapper.class)
public interface ExchangeRatesSnapshotRecordMapper {

    ExchangeRatesSnapshot toDomain(ExchangeRateSnapshotRecord record, List<ExchangeRateRecord> rates);

    ExchangeRateSnapshotRecord toRecord(ExchangeRatesSnapshot exchangeRatesSnapshot);

}
