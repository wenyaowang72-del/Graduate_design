package com.example.des.services.impl;

import com.example.des.exceptions.GameNotFoundException;
import com.example.des.exceptions.RoleNotFoundException;
import com.example.des.models.Game;
import com.example.des.models.Role;
import com.example.des.models.vo.FaceResultVo;
import com.example.des.services.GameService;
import com.example.des.services.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final GameService gameService;

    @Override
    public FaceResultVo addSmileFace(String roomId, String roleName) throws Exception {
        return addFace(roomId, roleName, Role::addSmileFace);
    }

    @Override
    public FaceResultVo addSadFace(String roomId, String roleName) throws Exception {
        return addFace(roomId, roleName, Role::addSadFace);
    }

    private FaceResultVo addFace(String roomId, String roleName, Consumer<Role> faceAdder) throws Exception {
        // find game
        Game gameContext = gameService.getGameContext(roomId);
        if (gameContext == null) {
            throw new GameNotFoundException("cannot find the game: " + roomId);
        }

        // find role
        Role role = gameContext.getRoom().getRoleHolder().getRole(roleName);
        if (role == null) {
            throw new RoleNotFoundException("No such role in the game: " + roleName);
        }

        // add face and package result synchronously
        FaceResultVo faceResultVO;
        synchronized (role) {
            // do the Consumer method if it is given, if not, just ignore
            if (faceAdder != null) {
                faceAdder.accept(role);
            }
            // get face
            faceResultVO = new FaceResultVo(roleName, role.getSmileFace(), role.getSadFace());
        }

        // return
        return faceResultVO;
    }

    @Override
    public FaceResultVo getFaces(String roomId, String roleName) throws Exception {
        return addFace(roomId, roleName, null);
    }
}
