package algorithms;

import datastructures.MyArrayList;

import java.nio.charset.StandardCharsets;

public class MerkleTree {

    private final int blockSize;
    private final int blockCount;
    private int comparedNodeCount;
    private int skippedNodeCount;

    private final MyArrayList<String> blockHashes;
    private final MyArrayList<MyArrayList<String>> levels;

    private final String rootHash;

    public MerkleTree(byte[] content, int blockSize, Hasher hasher) {

        if (content == null) {
            throw new IllegalArgumentException("Content cannot be null.");
        }
        if (blockSize <= 0) {
            throw new IllegalArgumentException("Block size must be positive.");
        }
        if (hasher == null) {
            throw new IllegalArgumentException("Hasher cannot be null.");
        }

        this.blockSize = blockSize;
        this.blockCount = (content.length + blockSize - 1) / blockSize;
        this.blockHashes = new MyArrayList<>();
        this.levels = new MyArrayList<>();

        buildTree(content, hasher);

        this.rootHash = levels.get(levels.size() - 1).get(0);
    }

    private void buildTree(byte[] content, Hasher hasher) {

        MyArrayList<String> leaves = new MyArrayList<>();

        for (int i = 0; i < content.length; i += blockSize) {

            int end = Math.min(i + blockSize, content.length);

            byte[] block = new byte[end - i];

            System.arraycopy(content, i, block, 0, block.length);

            String leafHash = hashLeaf(block, hasher);

            blockHashes.add(leafHash);
            leaves.add(leafHash);
        }

        if (leaves.isEmpty()) {
            leaves.add(hashLeaf(new byte[0], hasher));
        }

        levels.add(leaves);

        MyArrayList<String> currentLevel = leaves;

        while (currentLevel.size() > 1) {

            MyArrayList<String> nextLevel = new MyArrayList<>();

            for (int i = 0; i < currentLevel.size(); i += 2) {

                String left = currentLevel.get(i);

                String right;

                if (i + 1 < currentLevel.size()) {
                    right = currentLevel.get(i + 1);
                } else {
                    right = left;
                }

                String parentHash = hashNode(left, right, hasher);

                nextLevel.add(parentHash);
            }

            levels.add(nextLevel);
            currentLevel = nextLevel;
        }
    }

    private String hashLeaf(byte[] content, Hasher hasher) {

        byte[] prefix = "leaf:".getBytes(StandardCharsets.UTF_8);

        byte[] data = new byte[prefix.length + content.length];

        System.arraycopy(prefix, 0, data, 0, prefix.length);

        System.arraycopy(content, 0, data, prefix.length, content.length);

        return hasher.hashBlob(data);
    }

    private String hashNode(String left, String right, Hasher hasher) {

        String content = "node:" + left + right;

        return hasher.hashBlob(content.getBytes(StandardCharsets.UTF_8));
    }

    public int getBlockSize() {
        return blockSize;
    }

    public int getBlockCount() {
        return blockCount;
    }

    public String getRootHash() {
        return rootHash;
    }

    public String getBlockHash(int index) {
        return blockHashes.get(index);
    }

    public int getLevelCount() {
        return levels.size();
    }

    public MyArrayList<String> getLevel(int index) {
        return levels.get(index);
    }

    public MyArrayList<Integer> findChangedBlocks(MerkleTree other) {

        if (other == null) {
            throw new IllegalArgumentException("Other tree cannot be null.");
        }

        if (this.blockSize != other.blockSize) {
            throw new IllegalArgumentException("Both trees must have the same block size.");
        }

        comparedNodeCount = 0;
        skippedNodeCount = 0;

        MyArrayList<Integer> changedBlocks = new MyArrayList<>();

        int startLevel = Math.min(this.getLevelCount(), other.getLevelCount()) - 1;

        int thisNodeCount = this.getLevel(startLevel).size();
        int otherNodeCount = other.getLevel(startLevel).size();

        int maxNodeCount = Math.max(thisNodeCount, otherNodeCount);

        for (int i = 0; i < maxNodeCount; i++) {
            compareNodes(other, startLevel, i, changedBlocks);
        }

        return changedBlocks;
    }

    private void compareNodes(MerkleTree other, int level, int index, MyArrayList<Integer> changedBlocks) {

        comparedNodeCount++;
        int blockRange = 1;

        for (int i = 0; i < level; i++) {
            blockRange *= 2;
        }

        int startBlock = index * blockRange;

        int thisEndBlock = Math.min(startBlock + blockRange, this.blockCount);

        int otherEndBlock = Math.min(startBlock + blockRange, other.blockCount);

        boolean thisNodeExists = index < this.getLevel(level).size();

        boolean otherNodeExists = index < other.getLevel(level).size();
        if (!thisNodeExists && !otherNodeExists) {
            return;
        }

        if (thisNodeExists && otherNodeExists && thisEndBlock == otherEndBlock && this.getLevel(level).get(index).equals(other.getLevel(level).get(index))) {
            skippedNodeCount++;
            return;
        }

        if (level == 0) {

            if (!thisNodeExists || !otherNodeExists) {
                changedBlocks.add(index);
            } else if (!this.getLevel(0).get(index)
                    .equals(other.getLevel(0).get(index))) {

                changedBlocks.add(index);
            }

            return;
        }
        compareNodes(other, level - 1, index * 2, changedBlocks);
        compareNodes(other, level - 1, index * 2 + 1, changedBlocks);
    }

    public int getComparedNodeCount() {
        return comparedNodeCount;
    }

    public int getSkippedNodeCount() {
        return skippedNodeCount;
    }
}
