/*
 * Copyright 2026 Rod MacKenzie.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package teamcity.jmx;

import jetbrains.buildServer.messages.Status;
import jetbrains.buildServer.serverSide.BuildHistory;
import jetbrains.buildServer.serverSide.BuildTypeTemplate;
import jetbrains.buildServer.serverSide.SBuildServer;
import jetbrains.buildServer.serverSide.SBuildType;
import jetbrains.buildServer.serverSide.SFinishedBuild;
import jetbrains.buildServer.serverSide.SProject;
import jetbrains.buildServer.serverSide.SRunningBuild;
import jetbrains.buildServer.vcs.SVcsRoot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProjectTest {

    private static final long BUILD_ID = 1234;

    private SBuildServer server;
    private BuildHistory history;
    private BuildStatistics stats;
    private SRunningBuild DUMMY_BUILD;
    private SRunningBuild SUCCESSFUL_BUILD;
    private SRunningBuild FAILED_BUILD;
    private SRunningBuild RUNNING_BUILD;

    @BeforeEach
    void setup() {
//        server = mock(SBuildServer.class);
//        history = mock(BuildHistory.class);
//        stats = new BuildStatistics();
//
//        when(server.getHistory()).thenReturn(history);
//
//        DUMMY_BUILD = mock(SRunningBuild.class);
//        SUCCESSFUL_BUILD = mock(SRunningBuild.class);
//        when(SUCCESSFUL_BUILD.getBuildStatus()).thenReturn(Status.NORMAL);
//        FAILED_BUILD = mock(SRunningBuild.class);
//        when(FAILED_BUILD.getBuildStatus()).thenReturn(Status.FAILURE);
//        RUNNING_BUILD = mock(SRunningBuild.class);
//        when(RUNNING_BUILD.getBuildId()).thenReturn(BUILD_ID);
//        when(RUNNING_BUILD.getBuildStatus()).thenReturn(Status.NORMAL);
    }

    @Test
    void emptyProject() {
        var serverProject = mock(SProject.class);
        var project = new Project(serverProject);

        assertEquals(0, project.getNumberOfBuildTypes());
        assertEquals(0, project.getNumberOfBuildTypeTemplates());
        assertEquals(0, project.getNumberOfSubProjects());
        assertEquals(0, project.getNumberOfVcsRoots());
    }

    @Test
    void projectWithTypes() {
        var serverProject = mock(SProject.class);
        SBuildType buildType = mock(SBuildType.class);
        when(buildType.getStatus()).thenReturn(Status.NORMAL);
        when(serverProject.getOwnBuildTypes()).thenReturn(List.of(buildType));
        when(serverProject.getOwnBuildTypeTemplates()).thenReturn(List.of(mock(BuildTypeTemplate.class)));
        when(serverProject.getOwnProjects()).thenReturn(List.of(mock(SProject.class)));
        when(serverProject.getOwnVcsRoots()).thenReturn(List.of(mock(SVcsRoot.class)));
        var project = new Project(serverProject);

        assertEquals(1, project.getNumberOfBuildTypes());
        assertEquals(1, project.getNumberOfBuildTypeTemplates());
        assertEquals(1, project.getNumberOfSubProjects());
        assertEquals(1, project.getNumberOfVcsRoots());
    }

    @Test
    void updateProject() {
        var serverProject = mock(SProject.class);
        SBuildType successfulBuildType = mock(SBuildType.class);
        when(successfulBuildType.getStatus()).thenReturn(Status.NORMAL);
        SBuildType failedBuildType = mock(SBuildType.class);
        when(failedBuildType.getStatus()).thenReturn(Status.FAILURE);
        SBuildType pausedBuiltType = mock(SBuildType.class);
        when(pausedBuiltType.isPaused()).thenReturn(true);
        when(serverProject.getOwnBuildTypes()).thenReturn(List.of(successfulBuildType, failedBuildType, pausedBuiltType));
        var project = new Project(serverProject);

        project.update();

        assertEquals(1, project.getNumberOfSuccessfulBuildTypes());
        assertEquals(1, project.getNumberOfFailedBuildTypes());
        assertEquals(1, project.getNumberOfPausedBuildTypes());
    }
}
