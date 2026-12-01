import java.awt.*;
import java.io.*;
import java.util.*;

import javax.imageio.ImageIO;
import javax.swing.*;

import org.openstreetmap.gui.jmapviewer.*;

public class Driver {

	// Declare class data
	private static final String TITLE = "Project 4 - Garrett";
	private static final String USER = "Project 4 - C S-2334";			// Identifying myself to OSM
	private static final Integer[] ANIMATION_TIMES = {15, 30, 60, 90};

	private static ArrayList<TripPoint> allPoints;						// Every point with stops
	private static ArrayList<TripPoint> movingPoints;					// Every point without stops

	private static JMapViewer mapViewer;
	private static JComboBox<Integer> timeBox;
	private static JCheckBox stopsBox;
	private static JButton playButton;
	private static Image character;
	private static IconMarker marker;

	private static int currentRun = 0;									// To detect new animations

	public static void main(String[] args) throws FileNotFoundException, IOException {

		// Read file and call stop detection
		TripPoint.readFile("triplog.csv");
		TripPoint.h1StopDetection();
		allPoints = TripPoint.getTrip();
		movingPoints = TripPoint.getMovingTrip();

		character = ImageIO.read(new File("raccoon.png"));

		// Set up frame, include your name in the title
		JFrame frame = new JFrame(TITLE);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setSize(1000, 750);
		frame.setLocationRelativeTo(null);
		frame.setLayout(new BorderLayout());

		// Set up Panel for input selections
		JPanel topPanel = new JPanel();

		// Play Button
		playButton = new JButton("Play");

		// CheckBox to enable/disable stops
		stopsBox = new JCheckBox("Include Stops");

		// ComboBox to pick animation time
		timeBox = new JComboBox<>(ANIMATION_TIMES);

		// Add all to top panel
		topPanel.add(new JLabel("Animation Time"));
		topPanel.add(timeBox);
		topPanel.add(stopsBox);
		topPanel.add(playButton);

		// Set up mapViewer
		mapViewer = new JMapViewer();

		Map<String, String> titleHeaders = new HashMap<>();
		titleHeaders.put("User-Agent", USER);
		mapViewer.setTileLoader(new OsmTileLoader(mapViewer, titleHeaders));

		frame.add(topPanel, BorderLayout.NORTH);
		frame.add(mapViewer, BorderLayout.CENTER);

		// Add listeners for GUI components
		playButton.addActionListener(e -> animateTrip());

		frame.setVisible(true);

		// Set the map center and zoom level
		centerMapOnTrip();
	}

	private static void centerMapOnTrip() {
		ArrayList<Coordinate> cords = new ArrayList<>();
		for (TripPoint p : allPoints) {
			cords.add(new Coordinate(p.getLat(), p.getLon()));
		}
		mapViewer.addMapPolygon(new MapPolygonImpl(cords));
		mapViewer.setDisplayToFitMapPolygons();
		mapViewer.removeAllMapPolygons();
	}

	// Animate the trip based on selections from the GUI components
	private static void animateTrip() {
		final int thisRun = ++currentRun;

		mapViewer.removeAllMapPolygons();
		mapViewer.removeAllMapMarkers();

		ArrayList<TripPoint> path;
		if (stopsBox.isSelected()) {
			path = allPoints;
		} else {
			path = movingPoints;
		}

		final int seconds = (int)timeBox.getSelectedItem();

		TripPoint first = path.get(0);
		marker = new IconMarker(new Coordinate(first.getLat(), first.getLon()), character);
		mapViewer.addMapMarker(marker);
		
    	new Thread(() -> runAnimation(path, seconds, thisRun)).start();
	}
	
	private static void runAnimation(ArrayList<TripPoint> path, int seconds, int thisRun) {
		long startTime = System.currentTimeMillis();
		long totalMilliseconds = seconds * 1000;
		
		int lastIndex = path.size() - 1;
		
		for (int i = 1; i <= lastIndex; i++) {
			// Sleep until the point's turn
			long wait = startTime + totalMilliseconds * i / lastIndex - System.currentTimeMillis();
			
			try {
				if (wait > 0) {
					Thread.sleep(wait);
				}
			} catch (Exception e) {
				return;
			}
			
			if (thisRun != currentRun) {
				return;
			}
			
			TripPoint previous = path.get(i - 1);
			TripPoint current = path.get(i);
			
			Coordinate from = new Coordinate(previous.getLat(), previous.getLon());
			Coordinate to = new Coordinate(current.getLat(), current.getLon());
			mapViewer.addMapPolygon(makeLine(from, to));
			
			marker.setLat(current.getLat());
			marker.setLon(current.getLon());
			mapViewer.repaint();
		}
	}
	
	private static MapPolygonImpl makeLine(Coordinate from, Coordinate to) {
		MapPolygonImpl line = new MapPolygonImpl(from, to, to);
		line.setColor(Color.RED);
		line.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));	// Should fix the jagged edge thing
		
		return line;
	}
}