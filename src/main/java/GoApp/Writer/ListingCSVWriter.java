package GoApp.Writer;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import GoApp.ListingCore.Generation.ListingListener;
import GoApp.ListingCore.Model.Listing;

public class ListingCSVWriter implements ListingListener {

	Collection<Throwable> errors = new ArrayList<>();
	
	private FileWriter fileWriter;
	private CSVPrinter csvPrinter;
	private List<ListingCSVHeader> columnOrder;
	private Path outputPath;
	
	public ListingCSVWriter(Path outPath) throws IOException {
		outputPath = outPath;
		Files.deleteIfExists(outputPath);
		checkFile();
	}
	
	public Collection<Throwable> getErrors() {
		return errors;
	}
	
	private synchronized void checkFile() throws IOException {
		
		if (Files.notExists(outputPath.getParent()))
			Files.createDirectories(outputPath.getParent());
		
		if (Files.notExists(outputPath))
			Files.createFile(outputPath);
		
		if (fileWriter == null)
			fileWriter = new FileWriter(outputPath.toFile());
		
		if (csvPrinter == null) {
			
			columnOrder = new ArrayList<>();
			for (ListingCSVHeader head : ListingCSVHeader.values())
				columnOrder.add(head);
			
			List<String> headers = new ArrayList<>();
			for (ListingCSVHeader head : columnOrder)
				headers.add(head.label);
			
			csvPrinter = new CSVPrinter(fileWriter,
					CSVFormat.DEFAULT.withHeader(
							headers.toArray(new String[]{})));
		}
	}
	
	
	private void writeListing(Listing listing) throws IOException {

		checkFile();
		
		ListingCSVRecord record = new ListingCSVRecord(listing);

		
		List<Object> values = new ArrayList<>();
		for (ListingCSVHeader head : columnOrder)
			values.add(record.get(head));
		
		csvPrinter.printRecord(values);
		csvPrinter.flush();
	}
	
	public void dispose() throws IOException {
		csvPrinter.close();
		fileWriter.close();
	}

	@Override
	public void listingGenerated(Listing listing) {
		
		if (listing.isParent()) {
			
			Collection<Listing> children = new ArrayList<>();
			try { children = listing.getChildren(); }
			catch (Exception exc) { errors.add(exc); }
			
			for (Listing child : children) {
				try { writeListing(child); }
				catch (Exception exc) { errors.add(exc); }
			}
		}
		
		try { writeListing(listing); }
		catch (Exception exc) { errors.add(exc); }
	}
}
