import jason.asSyntax.*;
import jason.environment.Environment;
import jason.environment.grid.GridWorldModel;
import jason.environment.grid.GridWorldView;
import jason.environment.grid.Location;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.util.Random;
import java.util.logging.Logger;

public class MarsEnv extends Environment {

    public static final int NUM_AGENTS = 5;

    public static final int GSize = 7; // grid size
    public static final int GARB = 16; // garbage code in grid model

    public static final Term ns = Literal.parseLiteral("next(slot)");
    public static final Term pg = Literal.parseLiteral("pick(garb)");
    public static final Term dg = Literal.parseLiteral("drop(garb)");
    public static final Term bg = Literal.parseLiteral("burn(garb)");

    static Logger logger = Logger.getLogger(MarsEnv.class.getName());

    private MarsModel model;
    private MarsView  view;

    @Override
    public void init(String[] args) {
        model = new MarsModel();
        view  = new MarsView(model);
        model.setView(view);
        updatePercepts();
    }

    @Override
    public boolean executeAction(String ag, Structure action) {
        logger.info(ag+" doing: "+ action);
        try {
            int agId = Integer.parseInt(ag.substring(1)) - 1;
            if (action.equals(ns)) {
                model.nextSlot(agId);
            } else if (action.getFunctor().equals("move_towards")) {
                int x = (int)((NumberTerm)action.getTerm(0)).solve();
                int y = (int)((NumberTerm)action.getTerm(1)).solve();
                model.moveTowards(agId, x,y);
            } else if (action.equals(pg)) {
                model.pickGarb(agId);
            } else if (action.equals(dg)) {
                model.dropGarb(agId);
            } else if (action.equals(bg)) {
                model.burnGarb(agId);
            } else {
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        updatePercepts();

        try {
            Thread.sleep(200);
        } catch (Exception e) {}
        informAgsEnvironmentChanged();
        return true;
    }

    /** creates the agents perception based on the MarsModel */
    void updatePercepts() {
        clearPercepts();

        for (int i = 0; i < NUM_AGENTS; i++) {
            Location loc = model.getAgPos(i);
            String agName = "r" + (i + 1);
            addPercept(Literal.parseLiteral("pos(" + agName + "," + loc.x + "," + loc.y + ")"));
            if (model.hasObject(GARB, loc)) {
                addPercept(Literal.parseLiteral("garbage(" + agName + ")"));
            }
        }
    }

    class MarsModel extends GridWorldModel {

        public static final int MErr = 2; // max error in pick garb
        int[] nerr = new int[NUM_AGENTS];
        boolean[] hasGarb = new boolean[NUM_AGENTS];

        Random random = new Random(System.currentTimeMillis());

        private MarsModel() {
            super(GSize, GSize, NUM_AGENTS);

            // initial location of agents
            try {
                setAgPos(0, 0, 0);

                Location r2Loc = new Location(GSize/2, GSize/2);
                setAgPos(1, r2Loc);

                Location r3Loc = new Location(1, 5);
                setAgPos(2, r3Loc);

                setAgPos(3, 0, 2);
                setAgPos(4, 0, 4);
            } catch (Exception e) {
                e.printStackTrace();
            }

            // initial location of garbage
            add(GARB, 3, 0);
            add(GARB, GSize-1, 0);
            add(GARB, 1, 2);
            add(GARB, 0, GSize-2);
            add(GARB, GSize-1, GSize-1);
        }

        void nextSlot(int agId) throws Exception {
            Location loc = getAgPos(agId);
            loc.x++;;
            if (loc.x == getWidth()) {
                loc.x = 0;
                loc.y++;
            }
            // finished searching the whole grid
            if (loc.y == getHeight()) {
                return;
            }
            setAgPos(agId, loc);
            for (int i = 0; i < NUM_AGENTS; i++) {
                if (i != agId) setAgPos(i, getAgPos(i));
            }
        }

        void moveTowards(int agId, int x, int y) throws Exception {
            Location loc = getAgPos(agId);
            if (loc.x < x)
                loc.x++;
            else if (loc.x > x)
                loc.x--;
            if (loc.y < y)
                loc.y++;
            else if (loc.y > y)
                loc.y--;
            setAgPos(agId, loc);
            for (int i = 0; i < NUM_AGENTS; i++) {
                if (i != agId) setAgPos(i, getAgPos(i));
            }
        }

        void pickGarb(int agId) {
            // r1 location has garbage
            if (model.hasObject(GARB, getAgPos(agId))) {
                // sometimes the "picking" action doesn't work
                // but never more than MErr times
                if (random.nextBoolean() || nerr[agId] == MErr) {
                    remove(GARB, getAgPos(agId));
                    nerr[agId] = agId;
                    hasGarb[agId] = true;
                } else {
                    nerr[agId]++;
                }
            }
        }
        void dropGarb(int agId) {
            if (hasGarb[agId]) {
                hasGarb[agId] = false;
                add(GARB, getAgPos(agId));
            }
        }
        void burnGarb(int agId) {
            // incinerator location has garbage
            if (model.hasObject(GARB, getAgPos(agId))) {
                remove(GARB, getAgPos(agId));
            }
        }
    }

    class MarsView extends GridWorldView {

        public MarsView(MarsModel model) {
            super(model, "Mars World", 600);
            defaultFont = new Font("Arial", Font.BOLD, 18); // change default font
            setVisible(true);
            repaint();
        }

        /** draw application objects */
        @Override
        public void draw(Graphics g, int x, int y, int object) {
            switch (object) {
            case MarsEnv.GARB:
                drawGarb(g, x, y);
                break;
            }
        }

        @Override
        public void drawAgent(Graphics g, int x, int y, Color c, int id) {
            boolean isCleaner = (id == 0 || id >= 3);

            String label = "R"+(id+1);
            c = Color.blue;
            if (isCleaner) {
                c = Color.yellow;
                if (((MarsModel)model).hasGarb[id]) {
                    label += " - G";
                    c = Color.orange;
                }
            }
            super.drawAgent(g, x, y, c, -1);
            if (isCleaner) {
                g.setColor(Color.black);
            } else {
                g.setColor(Color.white);
            }
            super.drawString(g, x, y, defaultFont, label);
            repaint();
        }

        public void drawGarb(Graphics g, int x, int y) {
            super.drawObstacle(g, x, y);
            g.setColor(Color.white);
            drawString(g, x, y, defaultFont, "G");
        }

    }
}
