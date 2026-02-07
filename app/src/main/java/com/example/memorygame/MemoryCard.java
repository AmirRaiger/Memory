
package com.example.memorygame;

public class MemoryCard {
    private final int imageResourceId;
    private boolean isFlipped;
    private boolean isMatched;

    public MemoryCard(int imageResourceId) {
        this.imageResourceId = imageResourceId;
        this.isFlipped = false;
        this.isMatched = false;
    }

    public int getImageResourceId() { return imageResourceId; }
    public boolean isFlipped() { return isFlipped; }
    public void setFlipped(boolean flipped) { isFlipped = flipped; }
    public boolean isMatched() { return isMatched; }
    public void setMatched(boolean matched) { isMatched = matched; }
}