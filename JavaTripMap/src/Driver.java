import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.Timer;

import javax.swing.*;

import org.openstreetmap.gui.jmapviewer.JMapViewer;

public class Driver {
	
	// Declare class data
	private static final String TITLE = "Project 4 - Garrett";
	private static final String USER = "Project4-C S-2334";				// Identifying myself to OSM
	private static final Integer[] ANIMATION_TIMES = {15, 30, 60, 90};
	private static final int MAP_MARGIN = 30;								// Space kept around the trip
	
	private static ArrayList<TripPoint> allPoints;						// Every point with stops
	private static ArrayList<TripPoint> movingPoints;					// Every point without stops
	
	private static JMapViewer mapViewer;
	private static JComboBox<Integer> timeBox;
	private static JCheckBox stopsBox;
	private static JButton playButton;
	private static Image character;
	private static IconMarker marker;
	private static Timer animationTimer;
	
	
    public static void main(String[] args) throws FileNotFoundException, IOException {

    	// Read file and call stop detection
    	
    	
    	// Set up frame, include your name in the title
    	
        
        // Set up Panel for input selections
        
    	
        // Play Button
         
    	
        // CheckBox to enable/disable stops
        
    	
        // ComboBox to pick animation time
        
    	
        // Add all to top panel
        
        
        // Set up mapViewer
        
        
        // Add listeners for GUI components
        

        // Set the map center and zoom level
        
        
    }
    
    // Animate the trip based on selections from the GUI components
    
}