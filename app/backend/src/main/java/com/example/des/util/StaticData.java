package com.example.des.util;

import java.util.ArrayList;
import java.util.List;

public class StaticData {
    public static final String ROOM_ID_PREFIX = "uuid:roomId";
    public static final String ROOM_PREFIX = "room";
    public static final String ROUND_PREFIX = "round";
    public static final String CHANNEL_PREFIX = "channel";
    public static final String STOMP_ROOM_TOPIC_PREFIX = "/topic/room/";
    public static final String STOMP_CHAT_TOPIC_PREFIX = "/topic/chat/";
    public static final int ROOM_CAPACITY = 21;

    // hash public channel id for reconnect
    public static final String HASHED_PUBLIC_CHANNEL_ID = "977423767";

    public static final int ACTION_FORMATION = 0;
    public static final int FREE_ARGUMENTS = 1;
    public static final int CALCULATING_SCORE = 2;


    public static String getRoomTopicChanel(String roomId) {
        return STOMP_ROOM_TOPIC_PREFIX + roomId;
    }
    public static String getChatTopicChanel(String channelId) {
        return STOMP_CHAT_TOPIC_PREFIX + channelId;
    }
}
