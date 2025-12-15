package com.example.demo.dto;

import lombok.Data;

/**
 * ДТО для вывода данных в консоль по гет-запросу "/read"
 */
@Data
public class ReadDTO {

    /**
     * Поле содержит текст сообщения, которое было в запросе на печать.
     */
    private String text;

    /**
     * Поле содержит количество повторений.
     */
    private Integer repeatTimes;
}
