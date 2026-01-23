package org.example;


import java.awt.*;

public class Wall extends MapSite {

    public Wall(Directions d) {
        direction = d;
    }

    private Directions direction;

    @Override
    public void draw(Image image) {
        super.draw(image);
        Graphics g = image.getGraphics();
        g.setColor(Color.BLUE);
        switch (direction) {
            case South:
            case North:
                g.drawLine(getX(), getY(), getX() + MapSite.LENGTH, getY());
                break;
            default:
                break;
        }


    }
}
