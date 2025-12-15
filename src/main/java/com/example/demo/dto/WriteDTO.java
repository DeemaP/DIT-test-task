package com.example.demo.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

// TODO валидация

/**
 * ДТО для отправки данных на печать консоль по пост-запросу "/write"
 */
@Data
public class WriteDTO {

    /**
     * Поле содержит имя пользователя, который запросил печать.
     */
    private String userName;

    /**
     * Поле содержит текст сообщения, которое запросил на печать пользователь.
     */
    private String text;

    /**
     * Поле содержит количество повторений печати сообщения, которое было в запросе на печать.
     */
    private Integer repeatTimes;

    /**
     * Поле содержит время паузы между выводом сообщений на печать в миллисекундах
     */
    private Long delay;
}
