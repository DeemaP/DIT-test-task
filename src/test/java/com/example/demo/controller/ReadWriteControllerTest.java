package com.example.demo.controller;

import com.example.demo.dto.WriteDTO;
import com.example.demo.service.ReadWriteService;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReadWriteController.class)
class ReadWriteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ReadWriteService readWriteService;

    private String testUsername = "username";
    private String testText = "test text";


    @Test
    void testWriteSuccess() throws Exception {
        WriteDTO writeDTO = createWriteDTO(testUsername, testText);
        when(readWriteService.write(writeDTO))
                .thenReturn(ResponseEntity.ok().build());

        mockMvc.perform(post("/user/write").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(writeDTO)))
                .andExpect(status().isOk());
    }

    @Test
    void testWriteFailedWhenInvalidDTO() throws Exception {
        WriteDTO writeDTO = createWriteDTO(testUsername, testText);
        writeDTO.setUserName(null);
        when(readWriteService.write(writeDTO))
                .thenReturn(ResponseEntity.badRequest().build());

        mockMvc.perform(post("/user/write").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(writeDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testReadSuccess_whenUserNameFilled() throws Exception {
        mockMvc.perform(get("/user/read").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUsername)))
                .andExpect(status().isOk());
    }

    @Test
    void testReadSuccess_whenUserNameNotFilledAndCalledOnce() throws Exception {
        mockMvc.perform(get("/user/read").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    private WriteDTO createWriteDTO(String username, String text) {
        WriteDTO dto = new WriteDTO();
        dto.setUserName(username);
        dto.setText(text);
        dto.setRepeatTimes(5);
        dto.setDelay(100L);

        return dto;
    }
}