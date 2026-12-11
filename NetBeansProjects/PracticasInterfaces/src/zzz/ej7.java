/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package zzz;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.JPanel;
import javax.swing.BorderFactory;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseMotionAdapter;

/**
 *
 * @author Alumno Mañana
 */
public class ej7 extends javax.swing.JFrame implements ActionListener {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ej7.class.getName());

    /**
     * Creates new form ej7
     */
    public ej7() {
        initComponents();
        getContentPane().setLayout(new java.awt.BorderLayout());
        add(new MyPanel());
        pack();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>                        

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        SwingUtilities.invokeLater(() -> new ej7().setVisible(true));
    }

    private static void createAndShowGUI() {
        System.out.println("Created GUI on EDT? "
                + SwingUtilities.isEventDispatchThread());
        JFrame f = new JFrame("Swing Paint Demo");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.add(new ej7());
        f.pack();
        f.setSize(250, 250);
        f.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        
    }

    class MyPanel extends JPanel {

        RedSquare redSquare = new RedSquare();
        private int squareX = 50;
        private int squareY = 50;
        private int squareW = 20;
        private int squareH = 20;

        public MyPanel() {
            setBorder(BorderFactory.createLineBorder(Color.black));
            addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    moveSquare(e.getX(), e.getY());
                }
            });

            addMouseMotionListener(new MouseAdapter() {
                public void mouseDragged(MouseEvent e) {
                    moveSquare(e.getX(), e.getY());
                }
            });
        }

        private void moveSquare(int x, int y) {
            int OFFSET = 1;
            if ((squareX != x) || (squareY != y)) {
                repaint(squareX, squareY, squareW + OFFSET, squareH + OFFSET);
                squareX = x;
                squareY = y;
                repaint(squareX, squareY, squareW + OFFSET, squareH + OFFSET);
            }
            final int CURR_X = redSquare.getX();
            final int CURR_Y = redSquare.getY();
            final int CURR_W = redSquare.getWidth();
            final int CURR_H = redSquare.getHeight();

            if ((CURR_X != x) || (CURR_Y != y)) {

                // The square is moving, repaint background 
                // over the old square location. 
                repaint(CURR_X, CURR_Y, CURR_W + OFFSET, CURR_H + OFFSET);

                // Update coordinates.
                redSquare.setX(x);
                redSquare.setY(y);

                // Repaint the square at the new location.
                repaint(redSquare.getX(), redSquare.getY(),
                        redSquare.getWidth() + OFFSET,
                        redSquare.getHeight() + OFFSET);
            }
        }

        public Dimension getPreferredSize() {
            return new Dimension(250, 200);
        }

        public void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawString("This is my custom Panel!", 10, 20);
            g.setColor(Color.RED);
            g.fillRect(squareX, squareY, squareW, squareH);
            g.setColor(Color.BLACK);
            g.drawRect(squareX, squareY, squareW, squareH);
            redSquare.paintSquare(g);
        }

        class RedSquare {

            private int xPos = 50;
            private int yPos = 50;
            private int width = 20;
            private int height = 20;

            public void setX(int xPos) {
                this.xPos = xPos;
            }

            public int getX() {
                return xPos;
            }

            public void setY(int yPos) {
                this.yPos = yPos;
            }

            public int getY() {
                return yPos;
            }

            public int getWidth() {
                return width;
            }

            public int getHeight() {
                return height;
            }

            public void paintSquare(Graphics g) {
                g.setColor(Color.RED);
                g.fillRect(xPos, yPos, width, height);
                g.setColor(Color.BLACK);
                g.drawRect(xPos, yPos, width, height);
            }

            public void actionPerformed(ActionEvent e) {

            }
        }
    }
}