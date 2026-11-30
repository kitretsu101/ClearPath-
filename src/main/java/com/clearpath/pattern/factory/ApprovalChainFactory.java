package com.clearpath.pattern.factory;

import com.clearpath.entity.StudentType;
import com.clearpath.pattern.chain.*;
import org.springframework.stereotype.Component;

@Component
public class ApprovalChainFactory {
    public ApprovalHandler create(StudentType type) {
        ApprovalHandler end = switch (type) {
            case RESIDENT -> new HallHandler(null);
            case NON_RESIDENT -> null;
        };
        return new DepartmentHandler(new LibraryHandler(new AccountsHandler(end)));
    }
}
