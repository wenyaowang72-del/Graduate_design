package com.example.des.enums;

public enum TimeOutEnum {

    ACTION("action statement"),
    ARGUMENT("argument phase"),
    ELECTION("election phase");

    private String type;

    TimeOutEnum(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

}
