package ua.pr2;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

@Mojo(name = "collect")
public class CollectPlugin extends AbstractMojo {

    @Parameter(defaultValue = "${project}", readonly = true, required = true)
    MavenProject project;

    private void collectFiles(File directory, List<File> files) {
        File[] filesDirectory = directory.listFiles();
        if (filesDirectory != null) {
            for (File file : filesDirectory) {
                if (file.isDirectory()) {
                    collectFiles(file, files);
                } else if (file.getName().endsWith(".java")) {
                    files.add(file);
                }
            }
        }
    }

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        List<File> files = new ArrayList<>();
        File directory = new File(project.getBasedir(), "src/main/java");
        File outputFile = new File(project.getBasedir(), "collected.txt");
        collectFiles(directory, files);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            for (File file : files) {
                List<String> lines = Files.readAllLines(file.toPath());
                for (String line : lines) {
                    writer.write(line);
                    writer.newLine();
                }
                writer.newLine();
            }
        } catch (IOException e) {
            throw new MojoExecutionException("Error while writing collected.txt", e);
        }
        getLog().info("Collected Java files into " + outputFile.getName());
    }
}