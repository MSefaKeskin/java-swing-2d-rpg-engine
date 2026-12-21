import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class GameWindow extends JFrame {
    private int upKey = KeyEvent.VK_UP;
    private int downKey = KeyEvent.VK_DOWN;
    private int leftKey = KeyEvent.VK_LEFT;
    private int rightKey = KeyEvent.VK_RIGHT;
    private int confirmKey = KeyEvent.VK_Z;
    private int cancelKey = KeyEvent.VK_X;
    private int menuKey = KeyEvent.VK_C;
    private int confirmKey2 = KeyEvent.VK_ENTER;
    private int cancelKey2 = KeyEvent.VK_SHIFT;
    private int menuKey2 = KeyEvent.VK_CONTROL;
    private int escapeKey = KeyEvent.VK_ESCAPE;

    private volatile boolean upKeyPressed = false;
    private volatile boolean downKeyPressed = false;
    private volatile boolean leftKeyPressed = false;
    private volatile boolean rightKeyPressed = false;
    private volatile boolean confirmKeyPressed = false;
    private volatile boolean cancelKeyPressed = false;
    private volatile boolean menuKeyPressed = false;
    private volatile boolean escapeKeyPressed = false;
    private final FadeOverlay fadeOverlay;

    public GameWindow() {
        requestFocusInWindow();

        Toolkit kit = Toolkit.getDefaultToolkit();
        Dimension screenSize = kit.getScreenSize();

        setSize(640,480);
        setLocation(screenSize.width / 2 - 320, screenSize.height / 2 - 240);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        fadeOverlay = new FadeOverlay();
        setGlassPane(fadeOverlay);

        setVisible(true);
        setFocusable(true);
        // checkKeyboardInput();
    }

    public void setFadeAlpha(float alpha) {
        fadeOverlay.setAlpha(alpha);
    }

    private static class FadeOverlay extends JComponent {
        private float alpha = 0f;

        FadeOverlay() {
            setOpaque(false);
            setFocusable(false);
            setVisible(false);
        }

        void setAlpha(float alpha) {
            this.alpha = Math.max(0f, Math.min(1f, alpha));
            setVisible(this.alpha > 0f);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (alpha <= 0f) {
                return;
            }
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setColor(new Color(0, 0, 0, Math.round(alpha * 255)));
            g2d.fillRect(0, 0, getWidth(), getHeight());
            g2d.dispose();
        }
    }

    public void checkKeyboardInput() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == upKey) {
                    upKeyPressed = true;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == upKey) {
                    upKeyPressed = false;
                }
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == downKey) {
                    downKeyPressed = true;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == downKey) {
                    downKeyPressed = false;
                }
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == leftKey) {
                    leftKeyPressed = true;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == leftKey) {
                    leftKeyPressed = false;
                }
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == rightKey) {
                    rightKeyPressed = true;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == rightKey) {
                    rightKeyPressed = false;
                }
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == confirmKey || e.getKeyCode() == confirmKey2) {
                    confirmKeyPressed = true;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == confirmKey || e.getKeyCode() == confirmKey2) {
                    confirmKeyPressed = false;
                }
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == cancelKey || e.getKeyCode() == cancelKey2) {
                    cancelKeyPressed = true;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == cancelKey || e.getKeyCode() == cancelKey2) {
                    cancelKeyPressed = false;
                }
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == menuKey || e.getKeyCode() == menuKey2) {
                    menuKeyPressed = true;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == menuKey || e.getKeyCode() == menuKey2) {
                    menuKeyPressed = false;
                }
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == escapeKey) {
                    escapeKeyPressed = true;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == escapeKey) {
                    escapeKeyPressed = false;
                }
            }
        });
    }

    public boolean isUpKeyPressed() {
        return upKeyPressed;
    }

    public boolean isDownKeyPressed() {
        return downKeyPressed;
    }

    public boolean isLeftKeyPressed() {
        return leftKeyPressed;
    }

    public boolean isRightKeyPressed() {
        return rightKeyPressed;
    }

    public boolean isConfirmKeyPressed() {
        return confirmKeyPressed;
    }

    public boolean isCancelKeyPressed() {
        return cancelKeyPressed;
    }

    public boolean isMenuKeyPressed() {
        return menuKeyPressed;
    }

    public boolean isEscapeKeyPressed() {
        return escapeKeyPressed;
    }
}
