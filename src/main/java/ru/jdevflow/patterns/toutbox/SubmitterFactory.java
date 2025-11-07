package ru.jdevflow.patterns.toutbox;

public interface SubmitterFactory {

    Submitter getSubmitter(String submitterName) throws IllegalArgumentException;

}
