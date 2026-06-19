package com.idcardmaker.model;

import java.nio.file.Path;
import java.util.List;

public record GenerationSummary(int total, int succeeded, int failed, List<Path> pngFiles, Path pdfFile) {}
