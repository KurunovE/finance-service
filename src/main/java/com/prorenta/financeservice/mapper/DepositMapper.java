package com.prorenta.financeservice.mapper;

import com.prorenta.financeservice.model.dto.DepositResponseDto;
import com.prorenta.financeservice.model.entity.Deposit;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DepositMapper {

    @Mapping(target = "currencyId", source = "currency.id")
    DepositResponseDto mapDepositToDepositResponseDto(Deposit deposit);
}
