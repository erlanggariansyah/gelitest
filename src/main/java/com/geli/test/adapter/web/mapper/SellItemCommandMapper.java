package com.geli.test.adapter.web.mapper;

import com.geli.test.adapter.web.dto.request.SellRequest;
import com.geli.test.application.dto.SellItemCommand;
import org.springframework.stereotype.Component;

@Component
public class SellItemCommandMapper {
    public SellItemCommand fromSellRequest(SellRequest request) {
        return new SellItemCommand(
                request.variantSku(),
                request.quantity()
        );
    }
}
