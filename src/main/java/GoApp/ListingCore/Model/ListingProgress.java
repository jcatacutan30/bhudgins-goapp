package GoApp.ListingCore.Model;

import java.util.concurrent.atomic.AtomicInteger;

import GoApp.ListingCore.Progress;

public class ListingProgress {
	
	private AtomicInteger total = new AtomicInteger();
	private AtomicInteger completed = new AtomicInteger();
	
	private Progress progress;
	
	public ListingProgress(Progress progress) {
		this.progress = progress;
	}
	
	public int getTotal() {
		return total.get();
	}
	
	public int getCompleted() {
		return completed.get();
	}
	
	public int getRemaining() {
		return (getTotal() - getCompleted());
	}
	
	public void incrementProgress() {
		incrementProgress(1);
	}
	
	public void incrementProgress(int i) {
		completed.addAndGet(i);
		progress.increment(i);
	}
	
	public void incrementTotal(int inc) {
		total.addAndGet(inc);
		progress.incrementTotal(inc);
	}
}
