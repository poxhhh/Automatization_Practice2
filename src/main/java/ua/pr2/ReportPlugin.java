package ua.pr2;

import org.apache.maven.model.Dependency;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;

import java.io.File;
import java.util.List;

@Mojo(name = "report")
public class ReportPlugin extends AbstractMojo {

    @Parameter(defaultValue = "${project}", readonly = true, required = true)
    MavenProject project;

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        getLog().info("Report for project: " + project.getName());
        getLog().info("Path: " + project.getBasedir().getAbsolutePath());
        getLog().info("Project JDK: " + System.getProperty("java.version"));

        getLog().info("Project dependencies: ");
        List<Dependency> dependencies = project.getDependencies();
        for(Dependency dependency : dependencies) {
            getLog().info(" - " + dependency.getGroupId() + ":" + dependency.getArtifactId() + ":" + dependency.getVersion());
        }

        getLog().info("Files in src:");
        File src = new File(project.getBasedir(), "src");
        if (src.exists() && src.isDirectory()) {
            reportFiles(src);
        } else {
            getLog().info("No src directory found.");
        }
    }

    private void reportFiles(File directory) {
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    reportFiles(file);
                } else {
                    getLog().info(" - " + file.getName());
                }
            }
        }
    }
}