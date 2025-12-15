package com.example.demo.service;

import com.example.demo.config.AppConfig;
import com.example.demo.dto.ReadDTO;
import com.example.demo.dto.WriteDTO;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Slf4j
class ReadWriteServiceTest {
    private ReadWriteService readWriteService;
    private AppConfig appConfig;
    private String unableUsername = "qweqweqwe";
    private int threadsCount = 5;

    @BeforeEach
    void setUp() {
        AppConfig appConfig = new AppConfig();
        appConfig.setNumberOfThreads(2);
        readWriteService = new ReadWriteService(appConfig);
    }

    @Test
    void testReadSingleUser_shouldPrintUserRequestHistory() throws InterruptedException {
        WriteDTO writeDTO = createWriteDTO("Pazinich", "PRINTMEPLS");
        String expected = "User = Pazinich RepeatTimes = 5 Text = PRINTMEPLS";
        readWriteService.write(writeDTO);
        Thread.sleep(1000L);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        readWriteService.readSingleUser(writeDTO.getUserName());
        String result = output.toString();

        assertThat(expected).isEqualToIgnoringWhitespace(result);
    }

    @Test
    void testReadSingleUser_shouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> readWriteService.readSingleUser(unableUsername));
    }

    @Test
    void testReadAllUsers_shouldPrintAllUsersHistory() throws InterruptedException, IOException {
        WriteDTO firstWriteDTO = createWriteDTO("Pazinich", "PRINTMEPLS123");
        WriteDTO secondWriteDTO = createWriteDTO("BlaBla", "PRINTMEPLS321");
        String firstExpected = "User = Pazinich RepeatTimes = 5 Text = PRINTMEPLS123";
        String secondExpected = "User = BlaBla RepeatTimes = 5 Text = PRINTMEPLS321";
        readWriteService.write(firstWriteDTO);
        readWriteService.write(secondWriteDTO);
        Thread.sleep(1000L);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        readWriteService.readAllUsers();
        Thread.sleep(1000L);

        String result = output.toString();

        assertThat(result).containsIgnoringWhitespaces(firstExpected);
        assertThat(result).containsIgnoringWhitespaces(secondExpected);
    }

    @Test
    void testWrite_shouldWriteDataToMap() throws InterruptedException {
        WriteDTO firstWriteDTO = createWriteDTO("Pazinich", "PRINTMEPLS123");
        WriteDTO secondWriteDTO = createWriteDTO("BlaBla", "PRINTMEPLS321");

        readWriteService.write(firstWriteDTO);
        readWriteService.write(secondWriteDTO);
        Thread.sleep(1000L);

        Map<String, ReadDTO> requestHistory = getHistoryMap(readWriteService);
        assertThat(requestHistory.get(firstWriteDTO.getUserName()).getText()).isEqualTo(firstWriteDTO.getText());
        assertThat(requestHistory.get(firstWriteDTO.getUserName()).getRepeatTimes()).isEqualTo(firstWriteDTO.getRepeatTimes());
        assertThat(requestHistory.get(secondWriteDTO.getUserName()).getText()).isEqualTo(secondWriteDTO.getText());
        assertThat(requestHistory.get(secondWriteDTO.getUserName()).getRepeatTimes()).isEqualTo(secondWriteDTO.getRepeatTimes());
    }

    @Test
    void testWrite_shouldPrintFromDiffThreads() throws InterruptedException {
        AppConfig appConfig = new AppConfig();
        appConfig.setNumberOfThreads(threadsCount);
        ReadWriteService readWriteService = new ReadWriteService(appConfig);
        List<WriteDTO> writeDTOs = createListOfWriteDTOs(threadsCount);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        writeDTOs.forEach(readWriteService::write);
        Thread.sleep(3000L);

        String result = output.toString();
        for (int i = 1; i <= threadsCount; i++) {
            assertThat(result).contains(String.format("-thread-%d", i));
        }
    }

    private WriteDTO createWriteDTO(String username, String text) {
        WriteDTO dto = new WriteDTO();
        dto.setUserName(username);
        dto.setText(text);
        dto.setRepeatTimes(5);
        dto.setDelay(100L);

        return dto;
    }

    private List<WriteDTO> createListOfWriteDTOs(int count) {
        List<WriteDTO> writeDTOs = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            writeDTOs.add(createWriteDTO(String.format("TestName%d", i), String.format("test text %d", i)));
        }

        return writeDTOs;
    }

    private Map<String, ReadDTO> getHistoryMap(ReadWriteService readWriteService) {
        Field map;
        try {
            map = ReadWriteService.class.getDeclaredField("map");
            map.setAccessible(true);
            return  (Map<String, ReadDTO>) map.get(readWriteService);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}