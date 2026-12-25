package com.example.ollama.service;

import com.example.ollama.entity.HelpDeskTicket;
import com.example.ollama.model.TicketRequest;
import com.example.ollama.repository.HelpDeskTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HelpDeskTicketService {

    private final HelpDeskTicketRepository helpDeskTicketRepository;

    public HelpDeskTicket createTicket(TicketRequest tickerRequest, String username) {
        var helpDeskTicket = HelpDeskTicket.builder()
                .issue(tickerRequest.issue())
                .username(username)
                .status("OPEN")
                .createdAt(LocalDateTime.now())
                .eta(LocalDateTime.now().plusDays(7))
                .build();
        return helpDeskTicketRepository.save(helpDeskTicket);

    }

    public List<HelpDeskTicket> getTicketByUsername(String username) {
        return helpDeskTicketRepository.findByUsername(username);
    }
}
