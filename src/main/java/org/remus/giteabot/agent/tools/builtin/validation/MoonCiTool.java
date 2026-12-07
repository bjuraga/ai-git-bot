package org.remus.giteabot.agent.tools.builtin.validation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.remus.giteabot.agent.tools.builtin.ToolCommandRunner;
import org.remus.giteabot.agent.tools.builtin.WorkspaceTool;
import org.remus.giteabot.agent.tools.model.ToolResult;
import org.remus.giteabot.agent.validation.Workspace;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Runs Moon CI using local working-tree change detection. This avoids revision comparisons,
 * so it works in the agent's shallow checkout while files are still uncommitted.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MoonCiTool implements WorkspaceTool {

    private final ToolCommandRunner commandRunner;

    @Override
    public Set<String> names() {
        return Set.of("moon-ci");
    }

    @Override
    public ToolResult execute(Workspace workspace, List<String> arguments) {
        List<String> command = new ArrayList<>(List.of("moon", "ci", "--affected", "local"));
        if (arguments != null) {
            for (String target : arguments) {
                if (target == null || target.isBlank()) continue;
                String normalized = target.strip();
                if (normalized.startsWith("-")) {
                    return new ToolResult(false, -1, "",
                            "moon-ci accepts task targets only, not CLI flags. The tool always "
                                    + "uses --affected local to avoid requiring full Git history.");
                }
                command.add(normalized);
            }
        }
        log.info("Running Moon CI with local affected detection: {}", command);
        return commandRunner.run(workspace.path(), command.toArray(String[]::new));
    }
}
