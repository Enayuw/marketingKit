package com.marketingkit.linkgo.domain.linkrule.enums;

import lombok.Getter;

@Getter
public enum LongUrlTypeEnum {

    FIXED_URL(1, "Fixed long URL"),
    DYNAMICS_RL(2, "Dynamic long URL"),
    DYNAMICS_RL_NOT_SPLICED(3, "Dynamic long URL(not split)");

    LongUrlTypeEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    private int value;

    private String desc;
}
