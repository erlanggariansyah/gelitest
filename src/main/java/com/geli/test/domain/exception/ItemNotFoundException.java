package com.geli.test.domain.exception;

import com.geli.test.domain.constant.BusinessConstant;

public class ItemNotFoundException extends RuntimeException {
    public ItemNotFoundException(String id) {
        super(String.format(BusinessConstant.ITEM_NOT_FOUND_MSG, id));
    }
}
