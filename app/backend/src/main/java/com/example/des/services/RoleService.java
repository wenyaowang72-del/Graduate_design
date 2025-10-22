package com.example.des.services;

import com.example.des.models.vo.FaceResultVo;

public interface RoleService {

    /**
     * add smile face for a role in a game
     * @param roomId
     * @param roleName
     */
    FaceResultVo addSmileFace(String roomId, String roleName) throws Exception;

    FaceResultVo addSadFace(String roomId, String roleName) throws Exception;

    FaceResultVo getFaces(String roomId, String roleName) throws Exception;

}
