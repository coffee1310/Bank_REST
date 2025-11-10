package com.example.bank_rest.util.redis;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class MessageSubscriber implements MessageListener {

    public static List<String> message_list = new ArrayList<>();

    @Override
    public void onMessage(Message message, byte[] pattern) {
        message_list.add(message.toString());
        log.info("Message received: " + message.getBody());
    }
}
