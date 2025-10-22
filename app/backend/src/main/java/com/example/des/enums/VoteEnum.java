package com.example.des.enums;

public enum VoteEnum {


    CURRENT_POLITICAL_ESTABLISHMENT("Current Political Establishment"),
    RADICAL_SHIFT_TO_THE_RIGHT("Radical Shift To The Right");

    private final String candidate;

    VoteEnum(String candidate) {
        this.candidate = candidate;
    }

    public String getCandidate() {
        return candidate;
    }

    public static VoteEnum fromCandidate(String candidate) {
        for (VoteEnum voteEnum : VoteEnum.values()) {
            if (voteEnum.getCandidate().equals(candidate)) {
                return voteEnum;
            }
        }
        throw new IllegalArgumentException("Unexpected value: " + candidate);  // 如果没有找到匹配项，抛出异常
    }

}
