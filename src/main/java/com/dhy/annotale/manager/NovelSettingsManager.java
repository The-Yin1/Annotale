package com.dhy.annotale.manager;

import com.dhy.annotale.NovelService;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@State(
    name = "NovelSettings",
    storages = @Storage("novel-settings.xml")
)
public class NovelSettingsManager implements PersistentStateComponent<NovelSettingsManager.NovelSettings> {
    
    private NovelSettings mySettings = new NovelSettings();
    
    public static NovelSettingsManager getInstance(Project project) {
        return project.getService(NovelSettingsManager.class);
    }
    
    @Nullable
    @Override
    public NovelSettings getState() {
        return mySettings;
    }
    
    @Override
    public void loadState(@NotNull NovelSettings state) {
        mySettings = state;
    }
    
    public String getLastNovelPath() {
        return mySettings.lastNovelPath;
    }
    
    public void setLastNovelPath(String path) {
        mySettings.lastNovelPath = path;
    }
    
    public NovelService.CommentType getLastCommentType() {
        return mySettings.lastCommentType;
    }
    
    public void setLastCommentType(NovelService.CommentType commentType) {
        mySettings.lastCommentType = commentType;
    }
    
    public int getLastDistributionRatio() {
        return mySettings.lastDistributionRatio;
    }
    
    public void setLastDistributionRatio(int ratio) {
        mySettings.lastDistributionRatio = ratio;
    }
    
    public int getLastMaxCommentLength() {
        return mySettings.lastMaxCommentLength;
    }
    
    public void setLastMaxCommentLength(int length) {
        mySettings.lastMaxCommentLength = length;
    }
    
    public static class NovelSettings {
        public String lastNovelPath = "";
        public NovelService.CommentType lastCommentType = NovelService.CommentType.SINGLE_LINE;
        public int lastDistributionRatio = 5;
        public int lastMaxCommentLength = 100;
    }
} 