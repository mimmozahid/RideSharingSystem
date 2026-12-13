package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.Driver;
import model.Ride;
import model.Rider;
import service.RideSharingService;

/**
 * Swing graphical user interface for the Ride Sharing System.
 */
public final class RideSharingGUI extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final String CARD_BOOKING = "BOOKING";
    private static final String CARD_RIDERS = "RIDERS";
    private static final String CARD_DRIVERS = "DRIVERS";
    private static final String CARD_HISTORY = "HISTORY";

    private static final Color NAV_BG = new Color(44, 62, 80);
    private static final Color NAV_BTN_BG = new Color(52, 73, 94);
    private static final Color NAV_BTN_ACTIVE = new Color(41, 128, 185);

    private final transient RideSharingService service;

    // Header summary
    private JLabel summaryLabel;

    // Left navigation & center cards
    private CardLayout cardLayout;
    private JPanel contentCardsPanel;
    private final transient Map<String, JButton> navButtons = new LinkedHashMap<>();

    // Ride Booking components
    private JPanel riderFieldPanel;
    private JTextField riderInputField;
    private JPopupMenu riderPopupMenu;
    private DefaultListModel<Rider> riderPopupListModel;
    private JList<Rider> riderPopupList;
    private JScrollPane riderPopupScroll;
    private transient Rider selectedRider;
    private boolean updatingRiderInput;
    private JLabel selectedRiderInfoLabel;
    private JTextField destinationField;
    private JComboBox<String> vehicleComboBox;
    private JComboBox<Driver> availableDriverComboBox;
    private boolean updatingDriverCombo;
    private JLabel driverAvailabilityLabel;
    private DefaultTableModel matchingDriversTableModel;
    private JTable matchingDriversTable;
    private JTextField distanceField;
    private JLabel estimatedFareLabel;

    // Riders components
    private JTextField riderNameField;
    private JTextField riderEmailField;
    private JTextField riderNidField;
    private JTextField riderLocationField;
    private JTextField riderWalletField;
    private DefaultTableModel ridersTableModel;
    private JTable ridersTable;

    // Drivers components
    private JTextField driverNameField;
    private JTextField driverEmailField;
    private JTextField driverNidField;
    private JTextField driverLocationField;
    private JComboBox<String> driverVehicleComboBox;
    private DefaultTableModel driversTableModel;
    private JTable driversTable;

    // Ride History components
    private DefaultTableModel ridesTableModel;
    private JTable ridesTable;

    // Activity & Ride Details log
    private JTextArea outputArea;

    public RideSharingGUI(RideSharingService service) {
        this.service = service;
        initializeFrame();
        buildLayout();
        refreshAllViews();
        switchSection(CARD_BOOKING);
        logMessage(service.toString());
    }

    private void initializeFrame() {
        setTitle(service.getCompanyName() + " - Ride Sharing System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1060, 720);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
    }

    private void buildLayout() {
        setLayout(new BorderLayout());

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createLeftNavPanel(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentCardsPanel = new JPanel(cardLayout);
        contentCardsPanel.add(createRideBookingPanel(), CARD_BOOKING);
        contentCardsPanel.add(createRidersPanel(), CARD_RIDERS);
        contentCardsPanel.add(createDriversPanel(), CARD_DRIVERS);
        contentCardsPanel.add(createRideHistoryPanel(), CARD_HISTORY);

        JPanel logPanel = createLogPanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, contentCardsPanel, logPanel);
        splitPane.setResizeWeight(0.68);
        splitPane.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(10, 4));
        header.setBackground(new Color(33, 47, 61));
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel titleLabel = new JLabel(service.getCompanyName() + " Ride Sharing System");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));

        summaryLabel = new JLabel();
        summaryLabel.setForeground(new Color(214, 234, 248));
        summaryLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));

        header.add(titleLabel, BorderLayout.WEST);
        header.add(summaryLabel, BorderLayout.EAST);
        return header;
    }

    private JPanel createLeftNavPanel() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(NAV_BG);
        sidebar.setPreferredSize(new Dimension(205, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));

        JLabel navTitle = new JLabel("NAVIGATION");
        navTitle.setForeground(new Color(174, 182, 191));
        navTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        navTitle.setBorder(BorderFactory.createEmptyBorder(0, 8, 10, 8));

        JPanel buttonsPanel = new JPanel(new GridLayout(4, 1, 0, 8));
        buttonsPanel.setOpaque(false);
        buttonsPanel.add(createNavButton("Book & Manage Ride", CARD_BOOKING));
        buttonsPanel.add(createNavButton("Riders", CARD_RIDERS));
        buttonsPanel.add(createNavButton("Drivers", CARD_DRIVERS));
        buttonsPanel.add(createNavButton("Ride History", CARD_HISTORY));

        JPanel topGroup = new JPanel(new BorderLayout());
        topGroup.setOpaque(false);
        topGroup.add(navTitle, BorderLayout.NORTH);
        topGroup.add(buttonsPanel, BorderLayout.CENTER);

        JLabel hintLabel = new JLabel("<html><small>IDs auto-generated:<br/>Riders: R-101+<br/>Drivers: D-101+</small></html>");
        hintLabel.setForeground(new Color(189, 195, 199));
        hintLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));

        sidebar.add(topGroup, BorderLayout.NORTH);
        sidebar.add(hintLabel, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton createNavButton(String text, String cardKey) {
        JButton button = new JButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(NAV_BTN_BG);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> switchSection(cardKey));
        navButtons.put(cardKey, button);
        return button;
    }

    private void switchSection(String cardKey) {
        cardLayout.show(contentCardsPanel, cardKey);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(cardKey);
            entry.getValue().setBackground(active ? NAV_BTN_ACTIVE : NAV_BTN_BG);
        }
    }

    private JPanel createRideBookingPanel() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Request or Manage a Ride"));
        GridBagConstraints gbc = createBaseGbc();

        riderFieldPanel = createSearchableRiderField();

        selectedRiderInfoLabel = new JLabel();
        selectedRiderInfoLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        selectedRiderInfoLabel.setForeground(new Color(44, 62, 80));

        destinationField = new JTextField("Rajshahi", 20);
        vehicleComboBox = new JComboBox<>(new String[] { "car", "bike", "cng" });
        vehicleComboBox.addActionListener(e -> {
            updateEstimatedFare();
            refreshAvailableDriversForSelectedVehicle();
        });

        availableDriverComboBox = new JComboBox<>();
        availableDriverComboBox.addActionListener(e -> syncTableSelectionFromDriverCombo());

        driverAvailabilityLabel = new JLabel();
        driverAvailabilityLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));

        distanceField = new JTextField("10", 10);
        addChangeListener(distanceField, this::updateEstimatedFare);

        estimatedFareLabel = new JLabel("300.00");
        estimatedFareLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        estimatedFareLabel.setForeground(new Color(30, 132, 73));

        addFormRow(formPanel, gbc, 0, "Select Rider (ID / Name):", riderFieldPanel);
        addFormRow(formPanel, gbc, 1, "Rider Status:", selectedRiderInfoLabel);
        addFormRow(formPanel, gbc, 2, "Destination:", destinationField);
        addFormRow(formPanel, gbc, 3, "Vehicle Type (car/bike/cng):", vehicleComboBox);
        addFormRow(formPanel, gbc, 4, "Available Driver (with ID):", availableDriverComboBox);
        addFormRow(formPanel, gbc, 5, "Driver Availability:", driverAvailabilityLabel);
        addFormRow(formPanel, gbc, 6, "Distance (km):", distanceField);
        addFormRow(formPanel, gbc, 7, "Estimated Fare:", estimatedFareLabel);

        matchingDriversTableModel = new DefaultTableModel(
            new String[] { "Driver ID", "Driver Name", "Vehicle Type", "Location", "Wallet" }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        matchingDriversTable = new JTable(matchingDriversTableModel);
        matchingDriversTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        matchingDriversTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updatingDriverCombo) {
                int row = matchingDriversTable.getSelectedRow();
                if (row >= 0 && row < availableDriverComboBox.getItemCount()) {
                    updatingDriverCombo = true;
                    availableDriverComboBox.setSelectedIndex(row);
                    updatingDriverCombo = false;
                }
            }
        });

        JScrollPane matchingScroll = new JScrollPane(matchingDriversTable);
        matchingScroll.setBorder(BorderFactory.createTitledBorder("Available Drivers Matching Selected Vehicle Type"));
        matchingScroll.setPreferredSize(new Dimension(0, 135));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        JButton requestRideBtn = new JButton("Request Ride");
        requestRideBtn.setBackground(new Color(40, 116, 166));
        requestRideBtn.setForeground(Color.WHITE);
        requestRideBtn.addActionListener(e -> handleRequestRide());

        JButton completeRideBtn = new JButton("Reach Destination (End Ride)");
        completeRideBtn.setBackground(new Color(30, 132, 73));
        completeRideBtn.setForeground(Color.WHITE);
        completeRideBtn.addActionListener(e -> handleCompleteRide());

        JButton showRideBtn = new JButton("Show Current Ride");
        showRideBtn.addActionListener(e -> handleShowCurrentRide());

        JButton summaryBtn = new JButton("Company Info");
        summaryBtn.addActionListener(e -> logMessage(service.toString()));

        buttonPanel.add(requestRideBtn);
        buttonPanel.add(completeRideBtn);
        buttonPanel.add(showRideBtn);
        buttonPanel.add(summaryBtn);

        container.add(formPanel, BorderLayout.NORTH);
        container.add(matchingScroll, BorderLayout.CENTER);
        container.add(buttonPanel, BorderLayout.SOUTH);
        return container;
    }

    private JPanel createRidersPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Register New Rider (ID Auto-Generated)"));
        GridBagConstraints gbc = createBaseGbc();

        riderNameField = new JTextField(12);
        riderEmailField = new JTextField(14);
        riderNidField = new JTextField(10);
        riderLocationField = new JTextField(12);
        riderWalletField = new JTextField("1000", 8);

        JButton addRiderBtn = new JButton("Add Rider");
        addRiderBtn.addActionListener(e -> handleAddRider());

        gbc.gridy = 0;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        formPanel.add(riderNameField, gbc);
        gbc.gridx = 2;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 3;
        formPanel.add(riderEmailField, gbc);
        gbc.gridx = 4;
        formPanel.add(new JLabel("NID:"), gbc);
        gbc.gridx = 5;
        formPanel.add(riderNidField, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Location:"), gbc);
        gbc.gridx = 1;
        formPanel.add(riderLocationField, gbc);
        gbc.gridx = 2;
        formPanel.add(new JLabel("Initial Wallet:"), gbc);
        gbc.gridx = 3;
        formPanel.add(riderWalletField, gbc);
        gbc.gridx = 4;
        gbc.gridwidth = 2;
        formPanel.add(addRiderBtn, gbc);

        ridersTableModel = new DefaultTableModel(
            new String[] { "Rider ID", "Name", "Email", "NID", "Location", "Wallet", "Ride Status" }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ridersTable = new JTable(ridersTableModel);
        ridersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton loadCashBtn = new JButton("Load Cash");
        loadCashBtn.addActionListener(e -> handleLoadCash());

        JButton updateLocationBtn = new JButton("Update Location");
        updateLocationBtn.addActionListener(e -> handleUpdateRiderLocation());

        JButton profileBtn = new JButton("Display Profile");
        profileBtn.addActionListener(e -> handleDisplayRiderProfile());

        actionsPanel.add(loadCashBtn);
        actionsPanel.add(updateLocationBtn);
        actionsPanel.add(profileBtn);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(ridersTable), BorderLayout.CENTER);
        panel.add(actionsPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createDriversPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Register New Driver (ID Auto-Generated)"));
        GridBagConstraints gbc = createBaseGbc();

        driverNameField = new JTextField(12);
        driverEmailField = new JTextField(14);
        driverNidField = new JTextField(10);
        driverLocationField = new JTextField(12);
        driverVehicleComboBox = new JComboBox<>(new String[] { "car", "bike", "cng" });

        JButton addDriverBtn = new JButton("Add Driver");
        addDriverBtn.addActionListener(e -> handleAddDriver());

        gbc.gridy = 0;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        formPanel.add(driverNameField, gbc);
        gbc.gridx = 2;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 3;
        formPanel.add(driverEmailField, gbc);
        gbc.gridx = 4;
        formPanel.add(new JLabel("NID:"), gbc);
        gbc.gridx = 5;
        formPanel.add(driverNidField, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Location:"), gbc);
        gbc.gridx = 1;
        formPanel.add(driverLocationField, gbc);
        gbc.gridx = 2;
        formPanel.add(new JLabel("Vehicle Type:"), gbc);
        gbc.gridx = 3;
        formPanel.add(driverVehicleComboBox, gbc);
        gbc.gridx = 4;
        gbc.gridwidth = 2;
        formPanel.add(addDriverBtn, gbc);

        driversTableModel = new DefaultTableModel(
            new String[] { "Driver ID", "Driver Name", "Vehicle Type", "Email", "NID", "Current Location", "Status", "Wallet Earnings" }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        driversTable = new JTable(driversTableModel);
        driversTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton updateLocBtn = new JButton("Update Location");
        updateLocBtn.addActionListener(e -> handleUpdateDriverLocation());

        JButton profileBtn = new JButton("Display Profile");
        profileBtn.addActionListener(e -> handleDisplayDriverProfile());

        actionsPanel.add(updateLocBtn);
        actionsPanel.add(profileBtn);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(driversTable), BorderLayout.CENTER);
        panel.add(actionsPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createRideHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        ridesTableModel = new DefaultTableModel(
            new String[] {
                "Rider", "Driver", "Vehicle", "Start", "Destination",
                "Distance (km)", "Fare", "Start Time", "End Time", "Status"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ridesTable = new JTable(ridesTableModel);
        panel.add(new JScrollPane(ridesTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createLogPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Ride Details & Activity Log"));

        outputArea = new JTextArea(6, 60);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JButton clearBtn = new JButton("Clear Log");
        clearBtn.addActionListener(e -> outputArea.setText(""));

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.add(clearBtn);

        panel.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        panel.add(bottomBar, BorderLayout.SOUTH);
        return panel;
    }

    private void handleRequestRide() {
        try {
            Rider rider = getSelectedRider();
            String destination = destinationField.getText();
            String vehicleType = (String) vehicleComboBox.getSelectedItem();
            Driver selectedDriver = (Driver) availableDriverComboBox.getSelectedItem();
            double distanceKm = parsePositiveDouble(distanceField.getText(), "Distance");

            logMessage("Looking for available " + vehicleType + " drivers...");
            service.requestRide(rider, destination, vehicleType, distanceKm, selectedDriver);
            logMessage("YAY!! We got a ride");
            logMessage(rider.showCurrentRide());
            refreshAllViews();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleCompleteRide() {
        try {
            Rider rider = getSelectedRider();
            service.completeRide(rider);
            logMessage("Ride completed! Rider " + rider.getId() + " (" + rider.getName()
                + ") reached destination: " + rider.getCurrentRide().getEndLocation());
            logMessage(rider.showCurrentRide());
            refreshAllViews();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleShowCurrentRide() {
        Rider rider = getSelectedRider();
        if (rider == null) {
            showError("Please select a rider.");
            return;
        }
        String details = rider.showCurrentRide();
        logMessage(details);
        JOptionPane.showMessageDialog(this, details, "Current Ride Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleAddRider() {
        try {
            String name = requireNonEmpty(riderNameField.getText(), "Rider name");
            String email = requireNonEmpty(riderEmailField.getText(), "Rider email");
            String nid = requireNonEmpty(riderNidField.getText(), "Rider NID");
            String location = requireNonEmpty(riderLocationField.getText(), "Rider location");
            double wallet = parseNonNegativeDouble(riderWalletField.getText(), "Initial wallet");

            Rider rider = new Rider(name, email, nid, location, wallet);
            service.addRider(rider);
            logMessage("Registered " + rider.displayProfile());

            clearFields(riderNameField, riderEmailField, riderNidField, riderLocationField);
            riderWalletField.setText("1000");

            selectedRider = rider;
            refreshAllViews();
            JOptionPane.showMessageDialog(this,
                "Rider registered with ID: " + rider.getId(),
                "Rider Registered",
                JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleLoadCash() {
        Rider rider = getSelectedTableRider();
        if (rider == null) {
            return;
        }
        String input = JOptionPane.showInputDialog(this, "Enter amount to load:", "Load Cash", JOptionPane.PLAIN_MESSAGE);
        if (input == null) {
            return;
        }
        try {
            double amount = parsePositiveDouble(input, "Amount");
            rider.loadCash(amount);
            logMessage(String.format("Loaded %.2f into %s (%s)'s wallet. New balance: %.2f",
                amount, rider.getName(), rider.getId(), rider.getWallet()));
            refreshAllViews();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleUpdateRiderLocation() {
        Rider rider = getSelectedTableRider();
        if (rider == null) {
            return;
        }
        String newLocation = JOptionPane.showInputDialog(this, "Enter new location:", rider.getCurrentLocation());
        if (newLocation == null) {
            return;
        }
        try {
            rider.updateLocation(requireNonEmpty(newLocation, "Location"));
            logMessage("Updated rider " + rider.getId() + " (" + rider.getName() + ") location to " + rider.getCurrentLocation());
            refreshAllViews();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleDisplayRiderProfile() {
        Rider rider = getSelectedTableRider();
        if (rider == null) {
            return;
        }
        String profile = rider.displayProfile();
        logMessage(profile);
        JOptionPane.showMessageDialog(this, profile, "Rider Profile", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleAddDriver() {
        try {
            String name = requireNonEmpty(driverNameField.getText(), "Driver name");
            String email = requireNonEmpty(driverEmailField.getText(), "Driver email");
            String nid = requireNonEmpty(driverNidField.getText(), "Driver NID");
            String location = requireNonEmpty(driverLocationField.getText(), "Driver location");
            String vehicleType = (String) driverVehicleComboBox.getSelectedItem();

            Driver driver = new Driver(name, email, nid, location, vehicleType);
            service.addDriver(driver);
            logMessage("Registered " + driver.displayProfile());

            clearFields(driverNameField, driverEmailField, driverNidField, driverLocationField);

            refreshAllViews();
            JOptionPane.showMessageDialog(this,
                "Driver registered with ID: " + driver.getId() + "\nName: " + driver.getName() + "\nVehicle: " + driver.getVehicleType(),
                "Driver Registered",
                JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleUpdateDriverLocation() {
        Driver driver = getSelectedTableDriver();
        if (driver == null) {
            return;
        }
        String newLocation = JOptionPane.showInputDialog(this, "Enter new location:", driver.getCurrentLocation());
        if (newLocation == null) {
            return;
        }
        try {
            driver.setCurrentLocation(requireNonEmpty(newLocation, "Location"));
            logMessage("Updated driver " + driver.getId() + " (" + driver.getName() + ") location to " + driver.getCurrentLocation());
            refreshAllViews();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleDisplayDriverProfile() {
        Driver driver = getSelectedTableDriver();
        if (driver == null) {
            return;
        }
        String profile = driver.displayProfile();
        logMessage(profile);
        JOptionPane.showMessageDialog(this, profile, "Driver Profile", JOptionPane.INFORMATION_MESSAGE);
    }

    private Rider getSelectedTableRider() {
        int row = ridersTable.getSelectedRow();
        if (row < 0) {
            showError("Select a rider from the table first.");
            return null;
        }
        return service.getRiders().get(row);
    }

    private Driver getSelectedTableDriver() {
        int row = driversTable.getSelectedRow();
        if (row < 0) {
            showError("Select a driver from the table first.");
            return null;
        }
        return service.getDrivers().get(row);
    }

    private void refreshAllViews() {
        refreshRiderSelection();

        ridersTableModel.setRowCount(0);
        for (Rider rider : service.getRiders()) {
            String rideStatus = "Idle";
            if (rider.getCurrentRide() != null) {
                rideStatus = rider.getCurrentRide().isCompleted() ? "Completed" : "Ongoing";
            }
            ridersTableModel.addRow(new Object[] {
                rider.getId(),
                rider.getName(),
                rider.getEmail(),
                rider.getNid(),
                rider.getCurrentLocation(),
                String.format("%.2f", rider.getWallet()),
                rideStatus
            });
        }

        driversTableModel.setRowCount(0);
        for (Driver driver : service.getDrivers()) {
            driversTableModel.addRow(new Object[] {
                driver.getId(),
                driver.getName(),
                driver.getVehicleType(),
                driver.getEmail(),
                driver.getNid(),
                driver.getCurrentLocation(),
                driver.isAvailable() ? "Available" : "On Ride",
                String.format("%.2f", driver.getWallet())
            });
        }

        ridesTableModel.setRowCount(0);
        for (Ride ride : service.getRides()) {
            ridesTableModel.addRow(new Object[] {
                ride.getRider() != null ? ride.getRider().getId() + " - " + ride.getRider().getName() : "-",
                ride.getDriver() != null ? ride.getDriver().getId() + " - " + ride.getDriver().getName() : "-",
                ride.getVehicle().toString(),
                ride.getStartLocation(),
                ride.getEndLocation(),
                String.format("%.1f", ride.getDistanceKm()),
                String.format("%.2f", ride.getEstimatedFare()),
                ride.getFormattedStartTime(),
                ride.getFormattedEndTime(),
                ride.isCompleted() ? "Completed" : "Ongoing"
            });
        }

        summaryLabel.setText(String.format(
            "Riders: %d  |  Drivers: %d  |  Total Rides: %d  |  Ongoing: %d",
            service.getRiders().size(),
            service.getDrivers().size(),
            service.getRides().size(),
            service.getOngoingRideCount()
        ));

        updateEstimatedFare();
        refreshAvailableDriversForSelectedVehicle();
    }

    private void refreshAvailableDriversForSelectedVehicle() {
        String selectedVehicle = (String) vehicleComboBox.getSelectedItem();
        Driver previouslySelectedDriver = (Driver) availableDriverComboBox.getSelectedItem();
        List<Driver> matchingDrivers = service.getAvailableDriversByVehicleType(selectedVehicle);

        DefaultComboBoxModel<Driver> driverComboModel = new DefaultComboBoxModel<>();
        matchingDriversTableModel.setRowCount(0);

        for (Driver driver : matchingDrivers) {
            driverComboModel.addElement(driver);
            matchingDriversTableModel.addRow(new Object[] {
                driver.getId(),
                driver.getName(),
                driver.getVehicleType(),
                driver.getCurrentLocation(),
                String.format("%.2f", driver.getWallet())
            });
        }
        updatingDriverCombo = true;
        availableDriverComboBox.setModel(driverComboModel);

        if (matchingDrivers.isEmpty()) {
            driverAvailabilityLabel.setForeground(new Color(192, 57, 43));
            driverAvailabilityLabel.setText("No available drivers for " + selectedVehicle + ".");
        } else {
            if (previouslySelectedDriver != null && matchingDrivers.contains(previouslySelectedDriver)) {
                availableDriverComboBox.setSelectedItem(previouslySelectedDriver);
            } else {
                availableDriverComboBox.setSelectedIndex(0);
            }
            syncTableSelectionFromDriverCombo();
            driverAvailabilityLabel.setForeground(new Color(30, 132, 73));
            driverAvailabilityLabel.setText(matchingDrivers.size() + " available " + selectedVehicle + " driver(s) ready.");
        }
        updatingDriverCombo = false;
    }

    private void syncTableSelectionFromDriverCombo() {
        int idx = availableDriverComboBox.getSelectedIndex();
        if (idx >= 0 && idx < matchingDriversTableModel.getRowCount()) {
            if (matchingDriversTable.getSelectedRow() != idx) {
                matchingDriversTable.setRowSelectionInterval(idx, idx);
            }
        }
    }

    private JPanel createSearchableRiderField() {
        JPanel wrapper = new JPanel(new BorderLayout(2, 0));

        riderInputField = new JTextField(24);
        riderInputField.setToolTipText("Type Rider ID or Name to filter, or click arrow to show all riders");

        JButton dropdownBtn = new JButton("\u25BC");
        dropdownBtn.setFocusable(false);
        dropdownBtn.setMargin(new Insets(2, 8, 2, 8));
        dropdownBtn.setToolTipText("Show all riders");

        riderPopupListModel = new DefaultListModel<>();
        riderPopupList = new JList<>(riderPopupListModel);
        riderPopupList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        riderPopupList.setFocusable(false);

        riderPopupScroll = new JScrollPane(riderPopupList);
        riderPopupScroll.setBorder(BorderFactory.createEmptyBorder());
        riderPopupScroll.setFocusable(false);

        riderPopupMenu = new JPopupMenu();
        riderPopupMenu.setFocusable(false);
        riderPopupMenu.setBorder(BorderFactory.createLineBorder(new Color(149, 165, 166)));
        riderPopupMenu.add(riderPopupScroll);

        addChangeListener(riderInputField, this::onRiderInputChanged);

        riderInputField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    if (!riderPopupMenu.isVisible()) {
                        String text = riderInputField.getText().trim();
                        List<Rider> items = (text.isEmpty() || selectedRider != null)
                            ? service.getRiders()
                            : service.searchRiders(text);
                        showRiderPopup(items);
                    } else if (riderPopupListModel.getSize() > 0) {
                        int next = Math.min(riderPopupList.getSelectedIndex() + 1, riderPopupListModel.getSize() - 1);
                        riderPopupList.setSelectedIndex(next);
                        riderPopupList.ensureIndexIsVisible(next);
                    }
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_UP && riderPopupMenu.isVisible()) {
                    int prev = Math.max(riderPopupList.getSelectedIndex() - 1, 0);
                    riderPopupList.setSelectedIndex(prev);
                    riderPopupList.ensureIndexIsVisible(prev);
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    if (riderPopupMenu.isVisible() && riderPopupList.getSelectedValue() != null) {
                        selectRider(riderPopupList.getSelectedValue());
                        riderPopupMenu.setVisible(false);
                    } else {
                        Rider resolved = resolveRiderFromText(riderInputField.getText());
                        if (resolved != null) {
                            selectRider(resolved);
                            riderPopupMenu.setVisible(false);
                        }
                    }
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE && riderPopupMenu.isVisible()) {
                    riderPopupMenu.setVisible(false);
                    e.consume();
                }
            }
        });

        riderPopupList.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int idx = riderPopupList.locationToIndex(e.getPoint());
                if (idx >= 0) {
                    Rider clicked = riderPopupListModel.getElementAt(idx);
                    selectRider(clicked);
                    riderPopupMenu.setVisible(false);
                    riderInputField.requestFocusInWindow();
                }
            }
        });

        dropdownBtn.addActionListener(e -> {
            if (riderPopupMenu.isVisible()) {
                riderPopupMenu.setVisible(false);
            } else {
                showRiderPopup(service.getRiders());
                riderInputField.requestFocusInWindow();
            }
        });

        wrapper.add(riderInputField, BorderLayout.CENTER);
        wrapper.add(dropdownBtn, BorderLayout.EAST);
        return wrapper;
    }

    private void onRiderInputChanged() {
        if (updatingRiderInput) {
            return;
        }
        String text = riderInputField.getText().trim();
        selectedRider = text.isEmpty() ? null : resolveRiderFromText(text);
        updateSelectedRiderInfo();

        List<Rider> matches = service.searchRiders(text);
        if (riderInputField.isFocusOwner()) {
            if (matches.isEmpty()) {
                riderPopupMenu.setVisible(false);
            } else {
                showRiderPopup(matches);
            }
        }
    }

    private void showRiderPopup(List<Rider> riders) {
        riderPopupListModel.clear();
        for (Rider rider : riders) {
            riderPopupListModel.addElement(rider);
        }
        if (riders.isEmpty()) {
            riderPopupMenu.setVisible(false);
            return;
        }
        if (selectedRider != null && riders.contains(selectedRider)) {
            riderPopupList.setSelectedValue(selectedRider, true);
        } else {
            riderPopupList.setSelectedIndex(0);
        }
        int visibleRows = Math.min(riders.size(), 6);
        int width = Math.max(riderFieldPanel.getWidth(), 320);
        int height = visibleRows * 24 + 6;
        riderPopupScroll.setPreferredSize(new Dimension(width, height));
        riderPopupMenu.pack();
        if (!riderPopupMenu.isVisible() && riderFieldPanel.isShowing()) {
            riderPopupMenu.show(riderFieldPanel, 0, riderFieldPanel.getHeight());
        }
    }

    private void selectRider(Rider rider) {
        updatingRiderInput = true;
        selectedRider = rider;
        riderInputField.setText(rider != null ? rider.toString() : "");
        updatingRiderInput = false;
        updateSelectedRiderInfo();
    }

    private Rider resolveRiderFromText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        String normalized = text.trim().toLowerCase();
        for (Rider rider : service.getRiders()) {
            if (rider.toString().equalsIgnoreCase(normalized)
                || rider.getId().equalsIgnoreCase(normalized)) {
                return rider;
            }
        }
        List<Rider> matches = service.searchRiders(normalized);
        return matches.size() == 1 ? matches.get(0) : null;
    }

    private Rider getSelectedRider() {
        Rider resolved = resolveRiderFromText(riderInputField.getText());
        if (resolved != null) {
            return resolved;
        }
        return selectedRider;
    }

    private void refreshRiderSelection() {
        List<Rider> allRiders = service.getRiders();
        if (selectedRider != null && allRiders.contains(selectedRider)) {
            selectRider(selectedRider);
        } else if (!allRiders.isEmpty()) {
            selectRider(allRiders.get(0));
        } else {
            selectRider(null);
        }
    }

    private void updateSelectedRiderInfo() {
        Rider selected = getSelectedRider();
        if (selected == null) {
            String query = riderInputField.getText().trim();
            if (!query.isEmpty()) {
                List<Rider> matches = service.searchRiders(query);
                if (matches.isEmpty()) {
                    selectedRiderInfoLabel.setText("No rider matches \"" + query + "\"");
                } else {
                    selectedRiderInfoLabel.setText(matches.size() + " riders match \"" + query + "\" — choose from dropdown");
                }
            } else {
                selectedRiderInfoLabel.setText("Type Rider ID / Name or click arrow to select");
            }
            return;
        }
        String status = "Ready to book";
        if (selected.getCurrentRide() != null && !selected.getCurrentRide().isCompleted()) {
            status = "In ongoing ride -> " + selected.getCurrentRide().getEndLocation();
        }
        selectedRiderInfoLabel.setText(String.format(
            "ID: %s  |  Location: %s  |  Wallet: %.2f  |  %s",
            selected.getId(),
            selected.getCurrentLocation(),
            selected.getWallet(),
            status
        ));
    }

    private void updateEstimatedFare() {
        String vehicleType = (String) vehicleComboBox.getSelectedItem();
        try {
            double distance = Double.parseDouble(distanceField.getText().trim());
            if (distance > 0) {
                double fare = Ride.calculateFare(vehicleType, distance);
                estimatedFareLabel.setText(String.format("%.2f", fare));
                return;
            }
        } catch (NumberFormatException ignored) {
            // Handled below by showing fallback text
        }
        estimatedFareLabel.setText("--");
    }

    private GridBagConstraints createBaseGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.28;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.72;
        panel.add(comp, gbc);
    }

    private void addChangeListener(JTextField field, Runnable onChange) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                onChange.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                onChange.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                onChange.run();
            }
        });
    }

    private void clearFields(JTextField... fields) {
        for (JTextField field : fields) {
            field.setText("");
        }
    }

    private String requireNonEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    private double parsePositiveDouble(String text, String fieldName) {
        try {
            double val = Double.parseDouble(text.trim());
            if (val <= 0) {
                throw new IllegalArgumentException(fieldName + " must be greater than 0.");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a valid number.");
        }
    }

    private double parseNonNegativeDouble(String text, String fieldName) {
        try {
            double val = Double.parseDouble(text.trim());
            if (val < 0) {
                throw new IllegalArgumentException(fieldName + " cannot be negative.");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a valid number.");
        }
    }

    private void logMessage(String message) {
        outputArea.append(message + "\n----------------------------------------\n");
        outputArea.setCaretPosition(outputArea.getDocument().getLength());
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input / Operation Error", JOptionPane.ERROR_MESSAGE);
    }
}
