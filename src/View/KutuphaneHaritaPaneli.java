package View;

import java.awt.BorderLayout;
import java.util.HashSet;
import java.util.Set;

import javax.swing.JPanel;
import javax.swing.event.MouseInputListener;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.input.CenterMapListener;
import org.jxmapviewer.input.PanKeyListener;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCursor;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.TileFactoryInfo;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointPainter;

public class KutuphaneHaritaPaneli extends JPanel {

    public KutuphaneHaritaPaneli() {
        setLayout(new BorderLayout());

        JXMapViewer mapViewer = new JXMapViewer();

        TileFactoryInfo info = new OSMTileFactoryInfo("OpenStreetMap", "https://tile.openstreetmap.org");
        DefaultTileFactory tileFactory = new DefaultTileFactory(info);
        mapViewer.setTileFactory(tileFactory);

        GeoPosition kutuphaneKonumu = new GeoPosition(39.9208, 32.8541);
        mapViewer.setZoom(5);
        mapViewer.setAddressLocation(kutuphaneKonumu);

        Set<Waypoint> isaretler = new HashSet<>();
        isaretler.add(new DefaultWaypoint(kutuphaneKonumu));
        WaypointPainter<Waypoint> isaretCizici = new WaypointPainter<>();
        isaretCizici.setWaypoints(isaretler);
        mapViewer.setOverlayPainter(isaretCizici);

        MouseInputListener surukleyici = new PanMouseInputListener(mapViewer);
        mapViewer.addMouseListener(surukleyici);
        mapViewer.addMouseMotionListener(surukleyici);
        mapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCursor(mapViewer));
        mapViewer.addMouseListener(new CenterMapListener(mapViewer));
        mapViewer.addKeyListener(new PanKeyListener(mapViewer));

        add(mapViewer, BorderLayout.CENTER);
    }
}