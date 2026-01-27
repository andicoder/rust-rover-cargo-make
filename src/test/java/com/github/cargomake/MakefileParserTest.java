package com.github.cargomake;

import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class MakefileParserTest {

    private final MakefileParser parser = new MakefileParser();

    @Test
    public void testParseTasksFromContent() {
        String content = """
                [tasks.build]
                description = "Build the project"
                command = "cargo"

                [tasks.test]
                description = "Run tests"

                [tasks._private]
                private = true

                [tasks.deploy]
                description = "Deploy"
                """;

        List<CargoMakeTask> tasks = parser.parseTasksFromContent(content);

        Assert.assertEquals(4, tasks.size());

        CargoMakeTask build = tasks.stream()
                .filter(t -> t.name().equals("build"))
                .findFirst().orElse(null);
        Assert.assertNotNull(build);
        Assert.assertEquals("Build the project", build.description());
        Assert.assertFalse(build.isPrivate());

        CargoMakeTask privateTask = tasks.stream()
                .filter(t -> t.name().equals("_private"))
                .findFirst().orElse(null);
        Assert.assertNotNull(privateTask);
        Assert.assertTrue(privateTask.isPrivate());
    }
}
