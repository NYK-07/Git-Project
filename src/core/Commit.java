package core;

import datastructures.AVLTree;

public class Commit {
    private String commitId;
    private String parentHash;
    private String authorName;
    private String authorEmail;
    private long timestamp;
    private String message;

    private String secondParentHash;

    private AVLTree<String, TrackedFile> files;

    public Commit(String commitId, String parentHash, String authorName, String authorEmail, long timestamp, String message) {

        this(commitId, parentHash, null, authorName, authorEmail, timestamp, message);
    }

    public Commit(String commitId, String parentHash, String secondParentHash, String authorName, String authorEmail, long timestamp, String message) {

        this.commitId = commitId;
        this.parentHash = parentHash;
        this.secondParentHash = secondParentHash;
        this.authorName = authorName;
        this.authorEmail = authorEmail;
        this.timestamp = timestamp;
        this.message = message;
        this.files = new AVLTree<>();
    }

    public String getCommitId() {
        return commitId;
    }

    public String getParentHash() {
        return parentHash;
    }

    public String getSecondParentHash() {
        return secondParentHash;
    }

    public String getAuthorName() {
        return authorName;
    }

    public String getAuthorEmail() {
        return authorEmail;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getMessage() {
        return message;
    }

    public AVLTree<String, TrackedFile> getFiles() {
        return files;
    }
}
