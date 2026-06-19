package com.idcardmaker.model;

import java.util.Optional;

public record TemplateBundle(TemplateDocument front, TemplateDocument back) {
    public boolean isDualSided() { return back != null; }
    public Optional<TemplateDocument> backTemplate() { return Optional.ofNullable(back); }
}
