package example;

import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

public class Semana6 extends Simulation {

    HttpProtocolBuilder protocolo = http
            .baseUrl("https://api-ecomm.gatling.io")
            .acceptHeader("application/json");

    ScenarioBuilder escenario = scenario("Correlacion")
            .exec(http("Crear sesion").get("/session")
                    .check(status().is(200))
                    .check(jsonPath("$.sessionId").saveAs("sessionId"))
                    .check(jsonPath("$.message").is("Session created")))
            .exitHereIfFailed()
            .pause(Duration.ofSeconds(1))

            .exec(http("Usar sesion").get("/session")
                    .header("X-Session-Id", "#{sessionId}")
                    .check(status().is(200)));
    {
        setUp(escenario.injectOpen(
                rampUsersPerSec(0).to(1).during(Duration.ofSeconds(20)),//Sube de 0 a 1 usuario por segundo en 20 segundos.
                constantUsersPerSec(1).during(Duration.ofSeconds(30)),//Mantén 1 por segundo durante 30 segundos.
                rampUsersPerSec(1).to(3).during(Duration.ofSeconds(5)),//Salta a 3 por segundo en 5 segundos
                constantUsersPerSec(3).during(Duration.ofSeconds(30)),//y mantenlo 30 segundos.
                constantUsersPerSec(1).during(Duration.ofSeconds(30))))//Vuelve a 1 por segundo y mantenlo 30 segundos.
                .protocols(protocolo)
                .slos(
                        slo.request("Crear sesion").responseTime().percentile(95.0).lt(1500.0),
                        slo.request("Usar sesion").responseTime().percentile(95.0).lt(800.0),
                        slo.requests().errorRatio().lt(1.0));
    }
}
