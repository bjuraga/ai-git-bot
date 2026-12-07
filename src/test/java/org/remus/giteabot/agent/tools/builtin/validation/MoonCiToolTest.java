package org.remus.giteabot.agent.tools.builtin.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.remus.giteabot.agent.tools.builtin.ToolCommandRunner;
import org.remus.giteabot.agent.tools.model.ToolResult;
import org.remus.giteabot.agent.validation.Workspace;

import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class MoonCiToolTest {
    private final ToolCommandRunner commandRunner = mock(ToolCommandRunner.class);
    private final MoonCiTool tool = new MoonCiTool(commandRunner);
    @TempDir Path tempDir;

    @Test
    void runsMoonCiWithLocalAffectedDetectionAndOptionalTargets() {
        Workspace workspace = Workspace.unmanaged(tempDir);
        ToolResult expected = new ToolResult(true, 0, "Moon CI passed", "");
        when(commandRunner.run(tempDir, "moon", "ci", "--affected", "local", ":build", ":test"))
                .thenReturn(expected);
        assertThat(tool.execute(workspace, List.of(":build", ":test"))).isSameAs(expected);
        verify(commandRunner).run(tempDir, "moon", "ci", "--affected", "local", ":build", ":test");
    }

    @Test
    void runsAllAffectedCiTasksWhenNoTargetsAreProvided() {
        Workspace workspace = Workspace.unmanaged(tempDir);
        ToolResult expected = new ToolResult(true, 0, "Moon CI passed", "");
        when(commandRunner.run(tempDir, "moon", "ci", "--affected", "local")).thenReturn(expected);
        assertThat(tool.execute(workspace, List.of())).isSameAs(expected);
        verify(commandRunner).run(tempDir, "moon", "ci", "--affected", "local");
    }

    @Test
    void refusesArgumentsThatCouldOverrideLocalAffectedDetection() {
        Workspace workspace = Workspace.unmanaged(tempDir);
        ToolResult result = tool.execute(workspace, List.of("--affected", "remote"));
        assertThat(result.success()).isFalse();
        assertThat(result.error()).contains("task targets only", "--affected local");
        verifyNoInteractions(commandRunner);
    }
}
