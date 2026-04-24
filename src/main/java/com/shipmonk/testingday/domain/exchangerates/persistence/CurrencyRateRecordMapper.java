package com.shipmonk.testingday.domain.exchangerates.persistence;

import com.shipmonk.testingday.domain.exchangerates.model.CurrencyRate;
import com.shipmonk.testingday.jooq.tables.records.ExchangeRateRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface CurrencyRateRecordMapper {
    CurrencyRate toDomain(ExchangeRateRecord record);

    @Mapping(target = "snapshotId", ignore = true)
    ExchangeRateRecord toRecord(CurrencyRate currencyRate);
}
