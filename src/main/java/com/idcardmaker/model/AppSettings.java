package com.idcardmaker.model;

import com.idcardmaker.service.TemplateBinder.PhotoStyle;

public final class AppSettings {
    private String lastTemplatePath;
    private String lastExcelPath;
    private String lastPhotoDirectory;
    private String lastOutputDirectory;
    private String lastLicenseKey;
    private PhotoStyle photoStyle = PhotoStyle.ROUNDED_RECTANGLE;

    public String getLastTemplatePath() { return lastTemplatePath; }
    public void setLastTemplatePath(String lastTemplatePath) { this.lastTemplatePath = lastTemplatePath; }
    public String getLastExcelPath() { return lastExcelPath; }
    public void setLastExcelPath(String lastExcelPath) { this.lastExcelPath = lastExcelPath; }
    public String getLastPhotoDirectory() { return lastPhotoDirectory; }
    public void setLastPhotoDirectory(String lastPhotoDirectory) { this.lastPhotoDirectory = lastPhotoDirectory; }
    public String getLastOutputDirectory() { return lastOutputDirectory; }
    public void setLastOutputDirectory(String lastOutputDirectory) { this.lastOutputDirectory = lastOutputDirectory; }
    public String getLastLicenseKey() { return lastLicenseKey; }
    public void setLastLicenseKey(String lastLicenseKey) { this.lastLicenseKey = lastLicenseKey; }
    public PhotoStyle getPhotoStyle() { return photoStyle; }
    public void setPhotoStyle(PhotoStyle photoStyle) { this.photoStyle = photoStyle; }

    public AppSettings copy() {
        AppSettings copy = new AppSettings();
        copy.setLastTemplatePath(lastTemplatePath);
        copy.setLastExcelPath(lastExcelPath);
        copy.setLastPhotoDirectory(lastPhotoDirectory);
        copy.setLastOutputDirectory(lastOutputDirectory);
        copy.setLastLicenseKey(lastLicenseKey);
        copy.setPhotoStyle(photoStyle);
        return copy;
    }
}
