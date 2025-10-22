package com.example.des.services;

import com.example.des.enums.VoteEnum;
import com.example.des.exceptions.GameNotFoundException;
import com.example.des.models.vo.NegotiationResultVo;
import com.example.des.models.vo.VoteResultVo;

public interface VoteService {

    int voteFor(String roomId, String roleName, VoteEnum target) throws Exception;

    VoteResultVo finishVote(String roomId) throws Exception;

    void negotiate(String roomId, String roleName, String party, boolean agree) throws Exception;

    NegotiationResultVo continueNegotiation(String roomId) throws Exception;

}
