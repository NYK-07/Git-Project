package service;

import algorithms.Hasher;
import algorithms.MerkleTree;
import core.Branch;
import core.Commit;
import core.Repository;
import datastructures.MyArrayList;
import exceptions.VcsException;

public class BlockService {

    private static final int BLOCK_SIZE = 1024;

    private final Repository repository;
    private final RepositoryStorageInterface storage;
    private final Hasher hasher;

    public BlockService(Repository repository, RepositoryStorageInterface storage, Hasher hasher) {
        this.repository = repository;
        this.storage = storage;
        this.hasher = hasher;
    }

    public String analyze(String relativePath) {

        if (!storage.workingFileExists(relativePath)) {
            throw new VcsException("File does not exist: " + relativePath);
        }

        byte[] currentContent = storage.readWorkingFile(relativePath);

        String latestCommitId;

        if (repository.isDetachedHead()) {
            latestCommitId = repository.getDetachedHeadCommitId();
        } else {
            Branch branch = repository.getBranches().getBranch(repository.getHeadBranch());

            if (branch == null) {
                throw new VcsException("Current branch was not found.");
            }

            latestCommitId = branch.getLatestCommitId();
        }

        if (latestCommitId == null) {
            throw new VcsException("There are no commits to compare with.");
        }

        Commit latestCommit = repository.getCommit(latestCommitId);

        if (latestCommit == null) {
            throw new VcsException("Latest commit was not found.");
        }

        byte[] committedContent = storage.readCommitFile(latestCommit, relativePath);

        MerkleTree currentTree = new MerkleTree(currentContent, BLOCK_SIZE, hasher);

        MerkleTree committedTree;

        if (committedContent == null) {
            committedTree = new MerkleTree(new byte[0], BLOCK_SIZE, hasher);
        } else {
            committedTree = new MerkleTree(committedContent, BLOCK_SIZE, hasher);
        }

        MyArrayList<Integer> changedBlocks = currentTree.findChangedBlocks(committedTree);

        StringBuilder result = new StringBuilder();

        result.append("File: ").append(relativePath).append("\n");
        result.append("Block Size: ").append(BLOCK_SIZE).append(" bytes\n");
        result.append("Block Count: ").append(currentTree.getBlockCount()).append("\n");
        result.append("Root Hash: ").append(currentTree.getRootHash()).append("\n");
        result.append("Compared Nodes: ").append(currentTree.getComparedNodeCount()).append("\n");
        result.append("Skipped Subtrees: ").append(currentTree.getSkippedNodeCount()).append("\n");

        result.append("Changed Blocks: ");

        if (changedBlocks.isEmpty()) {
            result.append("None");
        } else {
            for (int i = 0; i < changedBlocks.size(); i++) {

                if (i > 0) {
                    result.append(", ");
                }

                result.append(changedBlocks.get(i));
            }
        }

        return result.toString();
    }
}
