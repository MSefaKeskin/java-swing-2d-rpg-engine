//import org.junit.Test;
//import java.sql.SQLException;
//import static org.junit.Assert.*;
//
///**
// * JUnit 4 tests for the core logic and database loading of the UndertaleJavaSwing project.
// */
//public class GameTests {
//
//    @Test
//    public void testHitboxCollisionDetection() {
//        Hitbox boxA = new Hitbox(10, 10, 40, 40);
//        Hitbox boxB = new Hitbox(30, 30, 40, 40);
//        Hitbox boxC = new Hitbox(100, 100, 20, 20);
//
//        assertTrue("Overlapping hitboxes should collide", boxA.collidesWith(boxB));
//        assertTrue("Collision should be symmetric", boxB.collidesWith(boxA));
//        assertFalse("Separated hitboxes should not collide", boxA.collidesWith(boxC));
//    }
//
//    @Test
//    public void testHitboxMovement() {
//        Hitbox box = new Hitbox(0, 0, 20, 20);
//        box.changeX(15);
//        box.changeY(25);
//
//        assertEquals(15, box.getRectangle().x);
//        assertEquals(25, box.getRectangle().y);
//
//        box.setCoordinates(50, 60);
//        assertEquals(50, box.getRectangle().x);
//        assertEquals(60, box.getRectangle().y);
//    }
//
//    @Test
//    public void testRoomWallCollisionAndTransition() {
//        Room nextRoom = new Room(null, null, (RoomTransition[]) null, new CameraBorders(0, 0), 100, 100);
//        Hitbox wall = new Hitbox(100, 100, 50, 50);
//        RoomTransition door = new RoomTransition(nextRoom, 200, 100, 40, 40, 300, 550);
//
//        Room room = new Room(
//                null,
//                new Hitbox[]{ wall },
//                new RoomTransition[]{ door },
//                new CameraBorders(0, 0, 400, 400),
//                50,
//                50
//        );
//
//        assertTrue("Player touching wall should collide", room.collidesWithWall(new Hitbox(120, 120, 20, 20)));
//        assertFalse("Player away from wall should not collide", room.collidesWithWall(new Hitbox(0, 0, 20, 20)));
//
//        RoomTransition triggered = room.findTriggeredTransition(new Hitbox(210, 110, 20, 20));
//        assertNotNull("Player inside transition zone should trigger it", triggered);
//        assertSame(nextRoom, triggered.getRoomToTransfer());
//        assertEquals(300, triggered.getTransferX());
//        assertEquals(550, triggered.getTransferY());
//
//        assertNull("Player outside transition zone should not trigger it",
//                room.findTriggeredTransition(new Hitbox(0, 0, 20, 20)));
//    }
//
//    @Test
//    public void testCameraBordersConstructors() {
//        CameraBorders b1 = new CameraBorders(10, 20, 300, 400);
//        assertEquals(10, b1.x1);
//        assertEquals(20, b1.y1);
//        assertEquals(300, b1.x2);
//        assertEquals(400, b1.y2);
//
//        CameraBorders b2 = new CameraBorders(500, 600);
//        assertEquals(0, b2.x1);
//        assertEquals(0, b2.y1);
//        assertEquals(500, b2.x2);
//        assertEquals(600, b2.y2);
//    }
//
//    @Test
//    public void testAnimationFrameCycling() {
//        Sprite s1 = new Sprite("assets/mainChara/down1.png");
//        Sprite s2 = new Sprite("assets/mainChara/down2.png");
//        Animation anim = new Animation(new Sprite[]{ s1, s2 }, 2);
//
//        assertSame("Frame 1 should stay on first sprite", s1, anim.iterateAnimation());
//        assertSame("Frame 2 should switch to second sprite", s2, anim.iterateAnimation());
//        assertSame("Frame 3 should stay on second sprite", s2, anim.iterateAnimation());
//        assertSame("Frame 4 should wrap back to first sprite", s1, anim.iterateAnimation());
//    }
//
//    @Test
//    public void testGameDatabaseLoadsPlayerAndWorld() throws SQLException {
//        GameDatabase db = new GameDatabase();
//        GameDatabase.PlayerConfig player = db.loadPlayerConfig("mainChara");
//        assertNotNull(player);
//        assertEquals("assets/mainChara/down1.png", player.initialSpritePath());
//        assertEquals(4, player.idleSprites().size());
//        assertEquals(4, player.walkAnimations().size());
//
//        GameDatabase.WorldData world = db.loadWorld();
//        assertNotNull(world);
//        assertNotNull(world.startingRoom());
//        assertEquals(3, world.rooms().size());
//        assertTrue(world.rooms().containsKey("ruins1"));
//        assertTrue(world.rooms().containsKey("ruins2"));
//        assertTrue(world.rooms().containsKey("ruins3"));
//    }
//}
