package dev.daniel.household_batch.tasklet;

import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;

import java.io.IOException;
import java.nio.file.*;

public class MoveFileTasklet implements Tasklet {

    private final String sourcePath;
    private final String targetPath;

    public MoveFileTasklet(String sourcePath, String targetPath) {
        this.sourcePath = sourcePath.startsWith("file:") ? sourcePath.substring(5) : sourcePath;
        this.targetPath = targetPath.startsWith("file:") ? targetPath.substring(5) : targetPath;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws IOException {
        Path source = Paths.get(sourcePath);
        Path targetDir = Paths.get(targetPath);

        if (!Files.exists(source)) {
            throw new IllegalStateException("Source file not found: " + source);
        }
        if (!Files.exists(targetDir)) {
            Files.createDirectories(targetDir);
        }

        Path target = targetDir.resolve(source.getFileName());
        Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);

        System.out.println("Moved file to: " + target);

        return RepeatStatus.FINISHED;
    }
}
