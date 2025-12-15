package com.example.demo.service;

import com.example.demo.config.AppConfig;
import com.example.demo.dto.ReadDTO;
import com.example.demo.dto.WriteDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

    /* TODO
        1. Вопрос к шатдауну в readAllUsers, он все ломает после первого же запроса выключая тредпул
        2. Если отмести шатдаун, то мы все равно будем падать в случае, если другой поток изменит мапу,
        пока мы будем по ней итерироваться, нужна синхронизация или потокобезопасная коллекция.
        3. Сохраняется только последний запрос пользователя, возможно нужно хранить историю всех запросов? Требюуется уточнение задания.
        4. Требуется обработка NPE в readSingleUser, если в коллекции его нет, стоит возвращать пользователю исключение.
        5. Так же обработка пустой коллекции в readAllUsers.

     */

/**
 * Сервисный класс, содержит методы:
 * {@link ReadWriteService#write(WriteDTO)} для вывода в консоль текста пользователя по запросу.
 * {@link ReadWriteService#readSingleUser(String)} для вывода в консоль текста и количества повторений последнего запроса конкретного пользователя.
 * {@link ReadWriteService#readAllUsers()} для вывода в консоль текста и количества повторений последних запросов всех пользователей.
 */
@Service
public class ReadWriteService {

    /**
     * Интеграция конфигурационного класса приложения, который содержит ссылки на поля в application.properties.
     */
    private final AppConfig appConfig;

    /**
     * ExecutorService для управления потоками. В конструкторе задан fixedThreadPool.
     */
    private final ExecutorService exec;

    /**
     * Мапа для хранения истории последнего запроса каждого пользователя.
     */
    private Map<String, ReadDTO> map;

    @Autowired
    public ReadWriteService(AppConfig appConfig) {
        this.appConfig = appConfig;
        this.exec = Executors.newFixedThreadPool(appConfig.getNumberOfThreads());
        this.map = new HashMap<>();
    }
//    @Value("${app.threads}")
//    private int numberOfThreads;
//    private  ExecutorService exec;
//    private  Map<String, ReadDTO> map;
//
//    @PostConstruct
//    public void initialize() {
//        this.exec = Executors.newFixedThreadPool(numberOfThreads);
//        this.map = new HashMap<>();
//    }


    /**
     * Метод печати в консоль последнего запроса конкретного пользователя.
     * @param userName имя пользователя, чей последний запрос требуется получить.
     * @return выводит в консоль последний запрос пользователя.
     */
    public void readSingleUser(String userName) {

        ReadDTO readDTO = map.get(userName);
        System.out.println("User = " + userName
                + " RepeatTimes = " + readDTO.getRepeatTimes()
                + " Text = " + readDTO.getText());
    }

    /**
     * Метод печати в консоль последних запросов всех пользователей
     * @return выводит в консоль последние запросы всех пользователей
     */
    public void readAllUsers() {
        map.forEach((key, value) ->
                exec.submit(() ->
                        System.out.println("User = " + key
                        + " RepeatTimes = " + value.getRepeatTimes()
                        + " Text = " + value.getText() + " Thread = " + Thread.currentThread().getName())
        ));

        exec.shutdown();
    }

    /**
     * Метод, принимающий {@link WriteDTO} и печатающий в консоль текст заданное количество раз с заданным промежутком времени в миллисекундах.
     * @param writeDTO {@link WriteDTO}, модель запроса для вывода на печать.
     * @return при успешном выполнении возвращает ResponseEntity.ok();
     */
    public ResponseEntity<Void> write(WriteDTO writeDTO) {
        exec.submit(() -> {
            for (int i=0; i < writeDTO.getRepeatTimes(); i++) {
                try {
                    System.out.println(writeDTO.getText()
                            + " Thread Name = " + Thread.currentThread().getName());
                    if (writeDTO.getDelay() != 0
                            && i != writeDTO.getRepeatTimes() - 1) {
                        Thread.sleep(writeDTO.getDelay());
                    }
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });

        ReadDTO readDTO = new ReadDTO();
        readDTO.setText(writeDTO.getText());
        readDTO.setRepeatTimes(writeDTO.getRepeatTimes());

        map.put(writeDTO.getUserName(), readDTO);

        return ResponseEntity.ok().build();

        //        CompletionService<String> completionService = new ExecutorCompletionService<>(exec);
//
//        for (int i=0; i < writeDTO.getRepeatTimes(); i++) {
//            int index = i;
//
//            completionService.submit(() -> {
//                try {
//                    if (writeDTO.getDelay() != 0 && index != writeDTO.getRepeatTimes() - 1) {
//                        Thread.sleep(writeDTO.getDelay());
//                    }
//                } catch (InterruptedException e) {
//                    throw new RuntimeException(e);
//                }
//                return writeDTO.getText();
//            });
//
//        }
//
//        for (int i=0; i < writeDTO.getRepeatTimes(); i++) {
//            System.out.println(completionService.take().get() + " Thread = " +  Thread.currentThread().getName());
//        }
    }

}
