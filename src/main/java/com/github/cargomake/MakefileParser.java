package com.github.cargomake;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MakefileParser {

    private static final Pattern TASK_HEADER_PATTERN =
            Pattern.compile("^\\s*\\[tasks\\.([a-zA-Z0-9_-]+)]", Pattern.MULTILINE);

    private static final Pattern DESCRIPTION_PATTERN =
            Pattern.compile("^\\s*description\\s*=\\s*\"([^\"]*)\"", Pattern.MULTILINE);

    private static final Pattern PRIVATE_PATTERN =
            Pattern.compile("^\\s*private\\s*=\\s*true", Pattern.MULTILINE);

    public List<CargoMakeTask> parseTasks(String makefilePath) {
        File file = new File(makefilePath);
        if (!file.exists() || !file.isFile()) {
            return List.of();
        }

        try {
            String content = Files.readString(file.toPath());
            return parseTasksFromContent(content);
        } catch (IOException e) {
            return List.of();
        }
    }

    public List<CargoMakeTask> parseTasksFromContent(String content) {
        List<CargoMakeTask> tasks = new ArrayList<>();

        Matcher headerMatcher = TASK_HEADER_PATTERN.matcher(content);
        List<int[]> headerPositions = new ArrayList<>();
        List<String> taskNames = new ArrayList<>();

        while (headerMatcher.find()) {
            headerPositions.add(new int[]{headerMatcher.start(), headerMatcher.end()});
            taskNames.add(headerMatcher.group(1));
        }

        for (int i = 0; i < headerPositions.size(); i++) {
            String taskName = taskNames.get(i);
            int sectionStart = headerPositions.get(i)[1];
            int sectionEnd = (i + 1 < headerPositions.size())
                    ? headerPositions.get(i + 1)[0]
                    : content.length();

            String sectionContent = (sectionStart < sectionEnd)
                    ? content.substring(sectionStart, sectionEnd)
                    : "";

            String description = null;
            Matcher descMatcher = DESCRIPTION_PATTERN.matcher(sectionContent);
            if (descMatcher.find()) {
                description = descMatcher.group(1);
            }

            boolean isExplicitlyPrivate = PRIVATE_PATTERN.matcher(sectionContent).find();
            boolean isPrivate = isExplicitlyPrivate || taskName.startsWith("_");

            tasks.add(new CargoMakeTask(taskName, description, isPrivate));
        }

        tasks.sort(Comparator.comparing(CargoMakeTask::name));
        return tasks;
    }
}
