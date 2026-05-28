package com.vvauban.devoracle.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping(path = "/api/oracle", produces = MediaType.APPLICATION_JSON_VALUE)
@Validated
@Tag(
        name = "Dev Oracle",
        description = "Funny endpoints to demo Spring Boot 4, OpenAPI 3.1, and Swagger UI"
)
public class DevOracleController {

    //1 GET dev type
    @Operation(
            summary = "Reveal your bad developer archetype",
            description = "Returns one random funny developer archetype. Perfect for a Swagger UI demo because it works with a simple GET."
    )
    @ApiResponse(
            responseCode = "200",
            description = "A random developer archetype has been revealed"
    )
    @GetMapping("/developer-type")
    DeveloperTypeResponse developerType() {
        DeveloperType type = pick(DEVELOPER_TYPES);
        return new DeveloperTypeResponse(type.name(), type.symptom(), type.survivalTip());
    }

    //2 POST dev horoscope
    @Operation(
            summary = "Get your developer horoscope of the day",
            description = "Submit a day and receive a random developer horoscope ranked from awful to awesome."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "A funny developer horoscope has been generated"),
            @ApiResponse(responseCode = "400", description = "The request body is invalid", content = @Content)
    })
    @PostMapping(path = "/dev-horoscope", consumes = MediaType.APPLICATION_JSON_VALUE)
    DevHoroscopeResponse devHoroscope(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "The day for which you want your developer horoscope",
                    required = true,
                    content = @Content(
                            examples = @ExampleObject(
                                    name = "Today",
                                    value = "{\"day\":\"2026-05-28\"}"
                            )
                    )
            )
            @Valid @RequestBody DevHoroscopeRequest request
    ) {
        HoroscopeTemplate horoscope = pick(HOROSCOPES);
        return new DevHoroscopeResponse(
                request.day(),
                horoscope.rank(),
                horoscope.mood(),
                horoscope.prophecy(),
                horoscope.punchline()
        );
    }

    //3 POST CI build prediction
    @Operation(
            summary = "Predict the success percentage of your CI build",
            description = "Submit a branch name and receive a random CI success percentage with a dramatic pipeline verdict."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The CI oracle has spoken"),
            @ApiResponse(responseCode = "400", description = "The branch name is invalid", content = @Content)
    })
    @PostMapping(path = "/ci-success-rate", consumes = MediaType.APPLICATION_JSON_VALUE)
    CiSuccessResponse ciSuccessRate(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "The branch name you want to submit to the CI oracle",
                    required = true,
                    content = @Content(
                            examples = @ExampleObject(
                                    name = "Feature branch",
                                    value = "{\"branchName\":\"feature/openapi-demo\"}"
                            )
                    )
            )
            @Valid @RequestBody CiSuccessRequest request
    ) {
        int percentage = ThreadLocalRandom.current().nextInt(0, 101);
        return new CiSuccessResponse(
                request.branchName(),
                percentage,
                verdictFor(percentage),
                commentFor(request.branchName(), percentage)
        );
    }

    @Schema(description = "Funny random developer archetype")
    public record DeveloperTypeResponse(
            @Schema(description = "The archetype name", example = "The Legacy Maintainer")
            String archetype,

            @Schema(description = "Funny symptom describing this developer type", example = "Can read ancient XML by smell and fears no WAR file.")
            String symptom,

            @Schema(description = "Advice to survive this archetype", example = "You are the bridge between archaeology and availability.")
            String survivalTip
    ) {
    }

    @Schema(description = "Request used to ask for a developer horoscope")
    public record DevHoroscopeRequest(
            @Schema(description = "The day of the horoscope", example = "2026-05-28")
            @NotNull
            LocalDate day
    ) {
    }

    @Schema(description = "Funny developer horoscope response")
    public record DevHoroscopeResponse(
            @Schema(description = "The requested day", example = "2026-05-28")
            LocalDate day,

            @Schema(description = "Rank from 1 awful to 10 awesome", example = "7", minimum = "1", maximum = "10")
            int rank,

            @Schema(description = "Smart mood label", example = "Productive")
            String mood,

            @Schema(description = "Main horoscope sentence", example = "Your abstractions will align with unusual diplomatic maturity.")
            String prophecy,

            @Schema(description = "Funny punchline", example = "Small commits, clean intent, suspiciously good coffee.")
            String punchline
    ) {
    }

    @Schema(description = "Request used to estimate CI success")
    public record CiSuccessRequest(
            @Schema(description = "Git branch name", example = "feature/openapi-demo")
            @NotBlank
            @Pattern(regexp = "^[a-zA-Z0-9._/-]+$", message = "Branch name must contain only letters, numbers, dots, underscores, slashes or hyphens")
            String branchName
    ) {
    }

    @Schema(description = "Random CI success prediction")
    public record CiSuccessResponse(
            @Schema(description = "The submitted branch name", example = "feature/openapi-demo")
            String branchName,

            @Schema(description = "Random predicted CI success percentage", example = "73", minimum = "0", maximum = "100")
            int successPercentage,

            @Schema(description = "Short verdict", example = "Cautiously optimistic")
            String verdict,

            @Schema(description = "Funny CI commentary", example = "A respectable branch with manageable chaos density.")
            String comment
    ) {
    }

//helpers stuff
    private static <T> T pick(List<T> values) {
        return values.get(ThreadLocalRandom.current().nextInt(values.size()));
    }

    private static String verdictFor(int percentage) {
        if (percentage <= 10) {
            return "Pipeline apocalypse";
        }
        if (percentage <= 30) {
            return "Technically possible, emotionally unlikely";
        }
        if (percentage <= 50) {
            return "Coin toss with YAML trauma";
        }
        if (percentage <= 70) {
            return "Cautiously optimistic";
        }
        if (percentage <= 90) {
            return "Strong signal, weak coffee";
        }
        return "Green build energy";
    }

    private static String commentFor(String branchName, int percentage) {
        if (branchName.toLowerCase().contains("hotfix")) {
            return "The word hotfix increased stress but improved narrative tension.";
        }
        if (branchName.toLowerCase().contains("main") || branchName.toLowerCase().contains("master")) {
            return "Deploying from the sacred branch requires clean karma and a second reviewer.";
        }
        if (branchName.toLowerCase().contains("wip")) {
            return "The CI noticed the branch name and started updating its résumé.";
        }
        if (percentage < 40) {
            return "The pipeline has concerns, and frankly, so should you.";
        }
        if (percentage > 85) {
            return "The pipeline is impressed. Do not ruin this with a force push.";
        }
        return "A respectable branch with manageable chaos density.";
    }

    private record DeveloperType(String name, String symptom, String survivalTip) {
    }

    private record HoroscopeTemplate(int rank, String mood, String prophecy, String punchline) {
    }

    private static final List<DeveloperType> DEVELOPER_TYPES = List.of(
            new DeveloperType(
                    "The Diva",
                    "Refuses to review pull requests unless the architecture diagram has proper lighting.",
                    "Add humility to your dependency graph."
            ),
            new DeveloperType(
                    "The Idealist",
                    "Still waiting for the perfect codebase before writing the first integration test.",
                    "Ship something useful before the philosophy becomes the product."
            ),
            new DeveloperType(
                    "The Rock Star",
                    "Fixes production at midnight, then makes sure everyone knows before sunrise.",
                    "Great impact. Now try documentation."
            ),
            new DeveloperType(
                    "The Aspiring Manager",
                    "Says 'strategic alignment' after renaming a variable.",
                    "Leadership starts with listening, not calendar inflation."
            ),
            new DeveloperType(
                    "The Hostage Taker",
                    "Owns the only working script and calls it 'tribal knowledge'.",
                    "Share the script before the script becomes the team lead."
            ),
            new DeveloperType(
                    "The Bull in the China Shop",
                    "Refactors the authentication module during a typo fix.",
                    "Use smaller commits. The porcelain is not the enemy."
            ),
            new DeveloperType(
                    "The Incompetent",
                    "Solves every bug by clearing the cache, including SQL syntax errors.",
                    "Slow down, read the stack trace, and befriend the debugger."
            ),
            new DeveloperType(
                    "The Extreme Underestimator",
                    "Calls a distributed migration 'a quick change before lunch'.",
                    "Multiply your estimate by reality. Then add testing."
            ),
            new DeveloperType(
                    "The Extreme Overestimator",
                    "Needs three sprints to rename a DTO because 'risks remain unknown'.",
                    "Not every variable is a regulatory program."
            ),
            new DeveloperType(
                    "The Soldier",
                    "Executes every ticket literally, including the typo in the acceptance criteria.",
                    "Obedience is useful. Judgment is seniority."
            ),
            new DeveloperType(
                    "The Technology Enamored",
                    "Adds Kubernetes to a TODO app because 'the platform must scale'.",
                    "Choose the tool after the problem introduces itself."
            ),
            new DeveloperType(
                    "The Legacy Maintainer",
                    "Can read ancient XML by smell and fears no WAR file.",
                    "You are the bridge between archaeology and availability."
            )
                                                                      );

    private static final List<HoroscopeTemplate> HOROSCOPES = List.of(
            new HoroscopeTemplate(1, "Catastrophic", "Mercury is in retrograde and so is your Git history.", "Today, even your linter will ask for emotional distance."),
            new HoroscopeTemplate(2, "Hostile", "The build server woke up with a taste for entropy.", "Every green checkmark is merely a red flag wearing makeup."),
            new HoroscopeTemplate(3, "Chaotic", "Your backlog will reproduce faster than rabbits in a monorepo.", "Expect scope creep with enterprise-grade confidence."),
            new HoroscopeTemplate(4, "Fragile", "The code will compile, but only because the JVM is being polite.", "Trust, but verify. Then verify the verification."),
            new HoroscopeTemplate(5, "Suspicious", "A flaky test will gaslight you with professional elegance.", "The bug is not hiding; it is networking."),
            new HoroscopeTemplate(6, "Acceptable", "Your day will be mostly deterministic, with minor pockets of nonsense.", "A decent day to merge, but not to brag."),
            new HoroscopeTemplate(7, "Productive", "Your abstractions will align with unusual diplomatic maturity.", "Small commits, clean intent, suspiciously good coffee."),
            new HoroscopeTemplate(8, "Promising", "The architecture gods grant you one reversible decision.", "Use it wisely before someone creates a shared utility module."),
            new HoroscopeTemplate(9, "Glorious", "The CI pipeline smiles upon your branch like a benevolent compiler.", "Today, your code reviews may contain actual kindness."),
            new HoroscopeTemplate(10, "Mythical", "You will delete more code than you write and still deliver more value.", "This is not luck. This is senior engineering with a cape.")
                                                                     );

}
