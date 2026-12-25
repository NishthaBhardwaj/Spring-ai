package com.example.ollama.tools;

import com.example.ollama.entity.HelpDeskTicket;
import com.example.ollama.model.TicketRequest;
import com.example.ollama.service.HelpDeskTicketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class HelpDeskTools {

    private final HelpDeskTicketService service;

    @Tool(
            name = "createTicket",
            description = """
        Create a support ticket.
        The input must be a JSON object with a property named
        ticketRequest. ticketRequest must contain an issue property.
        """, returnDirect = true
    )
    public String createTicket(
            @ToolParam(
                    description = "A nested ticketRequest object containing issue"
            )
            TicketRequest ticketRequest,
            ToolContext toolContext) {

        log.info("Ticket request received: {}", ticketRequest);

        if (ticketRequest == null || ticketRequest.issue() == null) {
            return "Ticket issue is required.";
        }

        String username =
                (String) toolContext.getContext().get("username");

        var savedTicket = service.createTicket(ticketRequest, username);

        return "Ticket #" + savedTicket.getId() + " created successfully.";
    }

    @Tool(name = "getTicketStatus", description = "Fetch the status of the open tickets based on a given username")
    List<HelpDeskTicket> getTicketStatus(ToolContext toolContext) {
        String username = (String) toolContext.getContext().get("username");
        log.info("Fetching ticket for the user: {}", username);
        return service.getTicketByUsername(username);

    }
}
