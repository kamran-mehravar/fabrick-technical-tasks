package com.fabrick.exercise.task1.controller;

import com.fabrick.exercise.task1.model.AsteroidPath;
import com.fabrick.exercise.task1.service.AsteroidService;
import com.fabrick.exercise.task1.util.PrettyUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Profile;



@RestController
@RequestMapping("/api/fabrick/v1.0/asteroids")
@RequiredArgsConstructor
public class AsteroidViewController {

    private final AsteroidService asteroidService;

    @GetMapping(value = "/{asteroidId}/paths/view", produces = MediaType.TEXT_HTML_VALUE)
    public Mono<String> viewAsteroidPaths(
            @PathVariable String asteroidId,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate
    ) {
        return asteroidService.getPaths(asteroidId, fromDate, toDate)
                .collectList()
                .map(this::toHtml);
    }

    

    private String toHtml(List<AsteroidPath> paths) {
        StringBuilder sb = new StringBuilder();
        sb.append("""
        <!doctype html>
        <html lang="en">
        <head>
          <meta charset="utf-8"/>
          <meta name="viewport" content="width=device-width, initial-scale=1"/>
          <title>Asteroid Paths</title>
          <style>
            body{font-family: system-ui, Arial, sans-serif; margin:24px; background:#0b1020; color:#e8f0ff;}
            h1{margin:0 0 12px 0; font-size:22px;}
            .card{background:#141b34; border:1px solid #232b4d; border-radius:14px; padding:18px; box-shadow:0 6px 18px rgba(0,0,0,.25);}
            table{width:100%; border-collapse:collapse; margin-top:10px;}
            th,td{padding:10px 12px; border-bottom:1px solid #263055; text-align:left; font-size:14px;}
            th{font-weight:600; color:#a9b7ff;}
            tr:hover{background:#111837;}
            .pill{display:inline-block; padding:4px 10px; border-radius:999px; background:#1d2750; border:1px solid #2a3a7a;}
            .muted{color:#9fb0d8;}
            .right{text-align:right;}
          </style>
        </head>
        <body>
        <div class="card">
          <h1>Asteroid Paths</h1>
        """);

        sb.append("<div class='muted'>Total segments: ")
          .append(paths.size())
          .append("</div>\n")
          .append("""
          <table>
            <thead>
              <tr>
                <th>#</th>
                <th>From</th>
                <th>To</th>
                <th>From Date</th>
                <th>To Date</th>
                <th class="right">Duration (days)</th>
              </tr>
            </thead>
            <tbody>
          """);

        int i = 1;
        for (AsteroidPath p : paths) {
            String from = PrettyUtil.prettyPlanet(p.getFromPlanet());
            String to   = PrettyUtil.prettyPlanet(p.getToPlanet());
            long days   = PrettyUtil.daysBetween(p.getFromDate(), p.getToDate());

            sb.append("<tr>")
              .append("<td>").append(i++).append("</td>")
              .append("<td><span class='pill'>").append(from).append("</span></td>")
              .append("<td><span class='pill'>").append(to).append("</span></td>")
              .append("<td>").append(p.getFromDate()).append("</td>")
              .append("<td>").append(p.getToDate()).append("</td>")
              .append("<td class='right'>").append(days).append("</td>")
              .append("</tr>\n");
        }

        sb.append("""
            </tbody>
          </table>
        </div>
        </body>
        </html>
        """);
        return sb.toString();
    }
}
