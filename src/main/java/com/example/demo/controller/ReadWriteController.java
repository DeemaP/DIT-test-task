package com.example.demo.controller;

import com.example.demo.dto.WriteDTO;
import com.example.demo.service.ReadWriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.Objects;
import java.util.concurrent.ExecutionException;



@RestController
@RequestMapping("/api/v1/user")
public class ReadWriteController {

    /* TODO
        1. Добавить валидацию входящих данных на requestParam и внутри DTO
        2. Возвращать в /read DTO, а не просто статус.
        3. Логику выбора вызываемого метода можно было бы перенести в сервис, не оставляя в контроллере
     */

    private final ReadWriteService readWriteService;

    @Autowired
    public ReadWriteController(ReadWriteService readWriteService) {
        this.readWriteService = readWriteService;
    }

    /**
     * Эндпоинт пост запроса на печать. На вход принимает {@link WriteDTO}, вызывает сервисный метод {@link ReadWriteService#write(WriteDTO)}
     * @param writeDTO - обязательное тело запроса для отправки запроса на печать.
     * @return - возвращает статус ok/ not ok
     */
    @PostMapping(value = "/write")
    public ResponseEntity<Void> write(@RequestBody WriteDTO writeDTO) {
        return readWriteService.write(writeDTO);
    }

    /**
    * Эндпоинт гет запроса на получение истории запросов на печать.
    * Вызывает сервисный метод {@link ReadWriteService#readSingleUser} или {@link ReadWriteService#readAllUsers()}, в зависимости от запроса.
    * C userName выводит в консоль историю запросов одного конкретного пользователя, без userName возвращает историю запросов всех
    * ползователей.
     * @param userName - необязательный параметр для вывода в консоль истории запросов всех юзеров или только одного.
     * @return - выводит в консоль историю запросов статус ok/ not ok
    */
    @GetMapping(value = "/read")
    public ResponseEntity<WriteDTO> read(@RequestParam(required = false) String userName) {
        if (Objects.nonNull(userName)) {
            readWriteService.readSingleUser(userName);
        } else {
            readWriteService.readAllUsers();
        }
        return ResponseEntity.ok().build();
    }

//    @GetMapping(value = {"/read", "/read/{user}"})
//    public ResponseEntity<WriteDTO> read(@PathVariable(required = false) String userName) {
//        if (Objects.nonNull(userName)) {
//            readWriteService.readSingleUser(userName);
//        } else {
//            readWriteService.readAllUsers();
//        }
//        return ResponseEntity.ok().build();
//    }

}
