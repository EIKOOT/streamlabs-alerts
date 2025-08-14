package com.example;

import com.example.StreamlabsPlugin;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class StreamlabsPanel extends PluginPanel {
    private final StreamlabsPlugin plugin;

    // Main panels
    private JPanel mainPanel;
    private JPanel statusPanel;
    private JPanel alertsPanel;
    private JPanel settingsPanel;
    private JPanel eventsPanel;
    private JPanel assignmentsPanel;

    // Components
    private JTextField hostField;
    private JTextField portField;
    private JList<StreamlabsPlugin.Alert> alertsList;
    private DefaultListModel<StreamlabsPlugin.Alert> alertsModel;
    private JCheckBox deathEventsBox;
    private JCheckBox dropEventsBox;
    private JCheckBox petEventsBox;
    private JLabel statusLabel;
    private JComboBox<StreamlabsPlugin.Alert> deathAlertCombo;
    private JComboBox<StreamlabsPlugin.Alert> dropAlertCombo;
    private JComboBox<StreamlabsPlugin.Alert> petAlertCombo;

    // UI Constants
    private static final Color HEADER_COLOR = ColorScheme.DARKER_GRAY_COLOR;
    private static final Color PANEL_COLOR = ColorScheme.DARK_GRAY_COLOR;
    private static final Font HEADER_FONT = new Font("Arial", Font.BOLD, 12);
    private static final Font LABEL_FONT = new Font("Arial", Font.PLAIN, 10);
    private static final Font SMALL_FONT = new Font("Arial", Font.PLAIN, 9);

    public StreamlabsPanel(StreamlabsPlugin plugin) {
        this.plugin = plugin;
        setLayout(new BorderLayout());
        setBackground(PANEL_COLOR);
        initComponents();
    }

    private void initComponents() {
        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(PANEL_COLOR);
        mainPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        createStatusPanel();
        createAlertsPanel();
        createSettingsPanel();
        createEventsPanel();
        createAssignmentsPanel();

        mainPanel.add(statusPanel);
        mainPanel.add(Box.createVerticalStrut(8));
        mainPanel.add(alertsPanel);
        mainPanel.add(Box.createVerticalStrut(8));
        mainPanel.add(settingsPanel);
        mainPanel.add(Box.createVerticalStrut(8));
        mainPanel.add(eventsPanel);
        mainPanel.add(Box.createVerticalStrut(8));
        mainPanel.add(assignmentsPanel);
        mainPanel.add(Box.createVerticalGlue());

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(null);
        scrollPane.setBackground(PANEL_COLOR);
        scrollPane.getViewport().setBackground(PANEL_COLOR);

        add(scrollPane, BorderLayout.CENTER);
    }

    private void createStatusPanel() {
        statusPanel = createSectionPanel("CONNECTION STATUS");

        JPanel statusContent = new JPanel(new BorderLayout(5, 5));
        statusContent.setBackground(PANEL_COLOR);
        statusContent.setBorder(new EmptyBorder(8, 8, 8, 8));

        statusLabel = new JLabel("●", SwingConstants.CENTER);
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        updateStatusLabel();

        JPanel statusInfo = new JPanel(new GridLayout(3, 1, 0, 2));
        statusInfo.setBackground(PANEL_COLOR);

        JLabel hostLabel = new JLabel("Host: " + plugin.getConfig().streamlabsHost());
        hostLabel.setFont(SMALL_FONT);
        hostLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);

        JLabel portLabel = new JLabel("Port: " + plugin.getConfig().streamlabsPort());
        portLabel.setFont(SMALL_FONT);
        portLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);

        JLabel apiLabel = new JLabel("Streamlabs Desktop API");
        apiLabel.setFont(SMALL_FONT);
        apiLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);

        statusInfo.add(apiLabel);
        statusInfo.add(hostLabel);
        statusInfo.add(portLabel);

        statusContent.add(statusLabel, BorderLayout.WEST);
        statusContent.add(statusInfo, BorderLayout.CENTER);

        JButton refreshBtn = createStyledButton("↻", "Refresh connection status");
        refreshBtn.setPreferredSize(new Dimension(24, 24));
        refreshBtn.addActionListener(e -> updateStatusLabel());
        statusContent.add(refreshBtn, BorderLayout.EAST);

        statusPanel.add(statusContent);
    }

    private void createAlertsPanel() {
        alertsPanel = createSectionPanel("ALERTS");

        JPanel alertsContent = new JPanel(new BorderLayout(0, 8));
        alertsContent.setBackground(PANEL_COLOR);
        alertsContent.setBorder(new EmptyBorder(8, 8, 8, 8));

        alertsModel = new DefaultListModel<>();
        alertsList = new JList<>(alertsModel);
        alertsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        alertsList.setFont(SMALL_FONT);
        alertsList.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        alertsList.setForeground(Color.WHITE);
        alertsList.setBorder(new EmptyBorder(4, 4, 4, 4));
        alertsList.setCellRenderer(new AlertListCellRenderer());

        JScrollPane alertsScrollPane = new JScrollPane(alertsList);
        alertsScrollPane.setPreferredSize(new Dimension(200, 80));
        alertsScrollPane.setBorder(new MatteBorder(1, 1, 1, 1, ColorScheme.MEDIUM_GRAY_COLOR));
        alertsContent.add(alertsScrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 4, 0));
        buttonPanel.setBackground(PANEL_COLOR);

        JButton refreshAlertsBtn = createStyledButton("Refresh");
        refreshAlertsBtn.addActionListener(e -> refreshAlerts());
        buttonPanel.add(refreshAlertsBtn);

        JButton testBtn = createStyledButton("Test");
        testBtn.addActionListener(e -> triggerSelectedAlert());
        buttonPanel.add(testBtn);

        JButton clearBtn = createStyledButton("Clear");
        clearBtn.addActionListener(e -> alertsModel.clear());
        buttonPanel.add(clearBtn);

        alertsContent.add(buttonPanel, BorderLayout.SOUTH);
        alertsPanel.add(alertsContent);
    }

    private void createSettingsPanel() {
        settingsPanel = createSectionPanel("SETTINGS");

        JPanel settingsContent = new JPanel();
        settingsContent.setLayout(new BoxLayout(settingsContent, BoxLayout.Y_AXIS));
        settingsContent.setBackground(PANEL_COLOR);
        settingsContent.setBorder(new EmptyBorder(8, 8, 8, 8));

        JLabel hostLabel = new JLabel("Streamlabs Host:");
        hostLabel.setFont(LABEL_FONT);
        hostLabel.setForeground(Color.WHITE);
        hostLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        hostField = new JTextField(plugin.getConfig().streamlabsHost());
        hostField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        hostField.setFont(SMALL_FONT);
        hostField.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        hostField.setForeground(Color.WHITE);
        hostField.setBorder(new CompoundBorder(
                new MatteBorder(1, 1, 1, 1, ColorScheme.MEDIUM_GRAY_COLOR),
                new EmptyBorder(2, 4, 2, 4)
        ));
        hostField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel portLabel = new JLabel("Streamlabs Port:");
        portLabel.setFont(LABEL_FONT);
        portLabel.setForeground(Color.WHITE);
        portLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        portField = new JTextField(String.valueOf(plugin.getConfig().streamlabsPort()));
        portField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        portField.setFont(SMALL_FONT);
        portField.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        portField.setForeground(Color.WHITE);
        portField.setBorder(new CompoundBorder(
                new MatteBorder(1, 1, 1, 1, ColorScheme.MEDIUM_GRAY_COLOR),
                new EmptyBorder(2, 4, 2, 4)
        ));
        portField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton saveSettingsBtn = createStyledButton("Save Settings");
        saveSettingsBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveSettingsBtn.addActionListener(e -> saveSettings());

        settingsContent.add(hostLabel);
        settingsContent.add(Box.createVerticalStrut(4));
        settingsContent.add(hostField);
        settingsContent.add(Box.createVerticalStrut(8));
        settingsContent.add(portLabel);
        settingsContent.add(Box.createVerticalStrut(4));
        settingsContent.add(portField);
        settingsContent.add(Box.createVerticalStrut(8));
        settingsContent.add(saveSettingsBtn);

        settingsPanel.add(settingsContent);
    }

    private void createEventsPanel() {
        eventsPanel = createSectionPanel("AUTO EVENTS");

        JPanel eventsContent = new JPanel();
        eventsContent.setLayout(new BoxLayout(eventsContent, BoxLayout.Y_AXIS));
        eventsContent.setBackground(PANEL_COLOR);
        eventsContent.setBorder(new EmptyBorder(8, 8, 8, 8));

        deathEventsBox = createStyledCheckBox("Death Events", plugin.getConfig().enableDeathEvents());
        dropEventsBox = createStyledCheckBox("Drop Events", plugin.getConfig().enableDropEvents());
        petEventsBox = createStyledCheckBox("Pet Events", plugin.getConfig().enablePetEvents());

        JButton saveEventsBtn = createStyledButton("Save Events");
        saveEventsBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveEventsBtn.addActionListener(e -> saveEventSettings());

        eventsContent.add(deathEventsBox);
        eventsContent.add(Box.createVerticalStrut(4));
        eventsContent.add(dropEventsBox);
        eventsContent.add(Box.createVerticalStrut(4));
        eventsContent.add(petEventsBox);
        eventsContent.add(Box.createVerticalStrut(8));
        eventsContent.add(saveEventsBtn);

        eventsPanel.add(eventsContent);
    }

    private void createAssignmentsPanel() {
        assignmentsPanel = createSectionPanel("ALERT ASSIGNMENTS");

        JPanel assignContent = new JPanel();
        assignContent.setLayout(new BoxLayout(assignContent, BoxLayout.Y_AXIS));
        assignContent.setBackground(PANEL_COLOR);
        assignContent.setBorder(new EmptyBorder(8, 8, 8, 8));

        // Death Alert
        JLabel deathLabel = createFieldLabel("Death Alert:");
        deathAlertCombo = createStyledComboBox();

        // Drop Alert
        JLabel dropLabel = createFieldLabel("Drop Alert:");
        dropAlertCombo = createStyledComboBox();

        // Pet Alert
        JLabel petLabel = createFieldLabel("Pet Alert:");
        petAlertCombo = createStyledComboBox();

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 4, 0));
        buttonPanel.setBackground(PANEL_COLOR);
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton refreshAssignBtn = createStyledButton("Refresh");
        refreshAssignBtn.addActionListener(e -> refreshAlertCombos());
        buttonPanel.add(refreshAssignBtn);

        JButton saveAssignBtn = createStyledButton("Save");
        saveAssignBtn.addActionListener(e -> saveAssignments());
        buttonPanel.add(saveAssignBtn);

        assignContent.add(deathLabel);
        assignContent.add(Box.createVerticalStrut(2));
        assignContent.add(deathAlertCombo);
        assignContent.add(Box.createVerticalStrut(6));
        assignContent.add(dropLabel);
        assignContent.add(Box.createVerticalStrut(2));
        assignContent.add(dropAlertCombo);
        assignContent.add(Box.createVerticalStrut(6));
        assignContent.add(petLabel);
        assignContent.add(Box.createVerticalStrut(2));
        assignContent.add(petAlertCombo);
        assignContent.add(Box.createVerticalStrut(8));
        assignContent.add(buttonPanel);

        assignmentsPanel.add(assignContent);
    }

    // Helper methods for creating styled components
    private JPanel createSectionPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_COLOR);
        panel.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, ColorScheme.MEDIUM_GRAY_COLOR),
                new EmptyBorder(0, 0, 0, 0)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(ColorScheme.BRAND_ORANGE);
        titleLabel.setBorder(new EmptyBorder(4, 8, 4, 8));
        titleLabel.setOpaque(true);
        titleLabel.setBackground(HEADER_COLOR);

        panel.add(titleLabel, BorderLayout.NORTH);
        return panel;
    }

    private JButton createStyledButton(String text) {
        return createStyledButton(text, null);
    }

    private JButton createStyledButton(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setFont(SMALL_FONT);
        button.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        button.setForeground(Color.WHITE);
        button.setBorder(new CompoundBorder(
                new MatteBorder(1, 1, 1, 1, ColorScheme.MEDIUM_GRAY_COLOR),
                new EmptyBorder(2, 6, 2, 6)
        ));
        button.setFocusPainted(false);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        if (tooltip != null) {
            button.setToolTipText(tooltip);
        }

        // Hover effects
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(ColorScheme.MEDIUM_GRAY_COLOR);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(ColorScheme.DARKER_GRAY_COLOR);
            }
        });

        return button;
    }

    private JCheckBox createStyledCheckBox(String text, boolean selected) {
        JCheckBox checkBox = new JCheckBox(text, selected);
        checkBox.setFont(LABEL_FONT);
        checkBox.setForeground(Color.WHITE);
        checkBox.setBackground(PANEL_COLOR);
        checkBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        checkBox.setFocusPainted(false);
        return checkBox;
    }

    private JComboBox<StreamlabsPlugin.Alert> createStyledComboBox() {
        JComboBox<StreamlabsPlugin.Alert> comboBox = new JComboBox<>();
        comboBox.setFont(SMALL_FONT);
        comboBox.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        comboBox.setForeground(Color.WHITE);
        comboBox.setBorder(new MatteBorder(1, 1, 1, 1, ColorScheme.MEDIUM_GRAY_COLOR));
        comboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        comboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        return comboBox;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    // Custom cell renderer for the alerts list
    private class AlertListCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

            if (value instanceof StreamlabsPlugin.Alert) {
                StreamlabsPlugin.Alert alert = (StreamlabsPlugin.Alert) value;
                setText(alert.getName());

                // Add type indicator with color
                String type = alert.getType().toLowerCase();
                Color typeColor = ColorScheme.LIGHT_GRAY_COLOR;

                if (type.contains("follow")) typeColor = Color.GREEN;
                else if (type.contains("donation")) typeColor = ColorScheme.BRAND_ORANGE;
                else if (type.contains("sub")) typeColor = Color.CYAN;

                setForeground(isSelected ? Color.WHITE : typeColor);
            }

            setFont(SMALL_FONT);
            setBackground(isSelected ? ColorScheme.MEDIUM_GRAY_COLOR : ColorScheme.DARKER_GRAY_COLOR);
            setBorder(new EmptyBorder(2, 4, 2, 4));

            return this;
        }
    }

    // Existing functionality methods with minor updates
    private void refreshAlerts() {
        SwingUtilities.invokeLater(() -> {
            alertsModel.clear();
            List<StreamlabsPlugin.Alert> alerts = plugin.fetchAlerts();
            for (StreamlabsPlugin.Alert alert : alerts) {
                alertsModel.addElement(alert);
            }
            updateStatusLabel();
            refreshAlertCombos();
        });
    }

    private void refreshAlertCombos() {
        List<StreamlabsPlugin.Alert> alerts = plugin.fetchAlerts();

        deathAlertCombo.removeAllItems();
        dropAlertCombo.removeAllItems();
        petAlertCombo.removeAllItems();

        StreamlabsPlugin.Alert noneOption = new StreamlabsPlugin.Alert("", "None (Default)", "");
        deathAlertCombo.addItem(noneOption);
        dropAlertCombo.addItem(noneOption);
        petAlertCombo.addItem(noneOption);

        for (StreamlabsPlugin.Alert alert : alerts) {
            deathAlertCombo.addItem(alert);
            dropAlertCombo.addItem(alert);
            petAlertCombo.addItem(alert);
        }

        setSelectedAlerts();
    }

    private void setSelectedAlerts() {
        String deathId = plugin.getConfig().deathAlertId();
        String dropId = plugin.getConfig().dropAlertId();
        String petId = plugin.getConfig().petAlertId();

        setComboSelection(deathAlertCombo, deathId);
        setComboSelection(dropAlertCombo, dropId);
        setComboSelection(petAlertCombo, petId);
    }

    private void setComboSelection(JComboBox<StreamlabsPlugin.Alert> combo, String alertId) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            StreamlabsPlugin.Alert alert = combo.getItemAt(i);
            if (alert.getId().equals(alertId)) {
                combo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void updateStatusLabel() {
        boolean isOnline = plugin.checkStreamlabsStatus();
        statusLabel.setText("●");
        statusLabel.setForeground(isOnline ? Color.GREEN : Color.RED);
        statusLabel.setToolTipText(isOnline ? "Streamlabs Online" : "Streamlabs Offline");
    }

    private void triggerSelectedAlert() {
        StreamlabsPlugin.Alert selected = alertsList.getSelectedValue();
        if (selected != null) {
            plugin.triggerAlert(selected.getType(), "Test alert: " + selected.getName());
            showSuccessMessage("Alert sent to Streamlabs!");
        } else {
            showErrorMessage("No alert selected");
        }
    }

    private void saveSettings() {
        try {
            String host = hostField.getText().trim();
            int port = Integer.parseInt(portField.getText().trim());

            if (host.isEmpty()) {
                showErrorMessage("Host cannot be empty");
                return;
            }

            // Save to config using configManager
            plugin.saveHostAndPort(host, port);

            // Update the status panel to reflect new values
            updateStatusPanel();

            showInfoMessage("Settings saved! Plugin will use new host/port immediately.");
        } catch (NumberFormatException e) {
            showErrorMessage("Invalid port number");
        }
    }

    private void updateStatusPanel() {
        // Update the status panel labels to show current config values
        SwingUtilities.invokeLater(() -> {
            // Find and update the status info labels
            Component[] components = ((JPanel) statusPanel.getComponent(1)).getComponents();
            for (Component comp : components) {
                if (comp instanceof JPanel) {
                    JPanel statusInfo = (JPanel) comp;
                    Component[] infoComponents = statusInfo.getComponents();
                    if (infoComponents.length >= 3) {
                        ((JLabel) infoComponents[1]).setText("Host: " + plugin.getConfig().streamlabsHost());
                        ((JLabel) infoComponents[2]).setText("Port: " + plugin.getConfig().streamlabsPort());
                    }
                    break;
                }
            }
            updateStatusLabel();
        });
    }

    private void saveEventSettings() {
        plugin.saveEventSettings(
                deathEventsBox.isSelected(),
                dropEventsBox.isSelected(),
                petEventsBox.isSelected()
        );
        showInfoMessage("Event settings saved! Changes applied immediately.");
    }

    private void saveAssignments() {
        StreamlabsPlugin.Alert deathAlert = (StreamlabsPlugin.Alert) deathAlertCombo.getSelectedItem();
        StreamlabsPlugin.Alert dropAlert = (StreamlabsPlugin.Alert) dropAlertCombo.getSelectedItem();
        StreamlabsPlugin.Alert petAlert = (StreamlabsPlugin.Alert) petAlertCombo.getSelectedItem();

        String deathId = deathAlert != null ? deathAlert.getId() : "";
        String dropId = dropAlert != null ? dropAlert.getId() : "";
        String petId = petAlert != null ? petAlert.getId() : "";

        plugin.saveAlertAssignments(deathId, dropId, petId);

        showInfoMessage("Alert assignments saved! Changes applied immediately.");
    }

    // Helper methods for styled dialogs
    private void showInfoMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}