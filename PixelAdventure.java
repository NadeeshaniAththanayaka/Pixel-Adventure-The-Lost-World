package game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.sound.sampled.*;

/** Pixel Adventure: The Lost World - Java 11 / Swing / Graphics2D */
public class PixelAdventure extends JPanel implements ActionListener, KeyListener, MouseListener {
    static final int W=480,H=300,SCALE=2;
    final javax.swing.Timer timer=new javax.swing.Timer(16,this);
    final BufferedImage frame=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);
    final Graphics2D g=frame.createGraphics();
    final Random random=new Random(7);
    enum Screen { MENU, LEVELS, SETTINGS, PLAY, PAUSE, GAMEOVER, VICTORY }
    Screen screen=Screen.MENU;
    int level=1, unlocked=1, score=0, lives=3, highScore=0;
    boolean sound=true, hard=false;
    Properties save=new Properties();
    Player player=new Player();
    ArrayList<Platform> platforms=new ArrayList<>(); ArrayList<Coin> coins=new ArrayList<>();
    ArrayList<Enemy> enemies=new ArrayList<>(); ArrayList<Particle> particles=new ArrayList<>();
    Rectangle door=new Rectangle(430,204,26,44);
    int camera=0, tick=0, worldWidth=1100, bossHp=5, attackTimer=0, invuln=0;
    String message=""; int messageTimer=0;
    Font pixel=new Font("Monospaced",Font.BOLD,10), small=new Font("Monospaced",Font.BOLD,8);
    Color[] sky={new Color(108,190,220),new Color(34,39,78),new Color(224,145,85)};
    Color[] ground={new Color(75,153,75),new Color(105,91,75),new Color(150,87,53)};
    Color[] accent={new Color(255,219,82),new Color(108,219,236),new Color(255,126,72)};
    public static void main(String[] a){ SwingUtilities.invokeLater(()->{ JFrame f=new JFrame("Pixel Adventure - The Lost World"); PixelAdventure p=new PixelAdventure(); f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); f.setResizable(false); f.add(p); f.pack(); f.setLocationRelativeTo(null); f.setVisible(true); p.requestFocusInWindow(); }); }
    PixelAdventure(){ setPreferredSize(new Dimension(W*SCALE,H*SCALE)); setFocusable(true); addKeyListener(this); addMouseListener(this); loadSave(); timer.start(); }
    void loadSave(){ try{ File d=new File(System.getProperty("user.home"),".pixeladventure"); d.mkdirs(); File f=new File(d,"progress.properties"); if(f.exists())try(FileInputStream in=new FileInputStream(f)){save.load(in);} unlocked=Math.max(1,Math.min(3,Integer.parseInt(save.getProperty("unlocked","1")))); highScore=Integer.parseInt(save.getProperty("highScore","0")); sound=Boolean.parseBoolean(save.getProperty("sound","true")); hard=Boolean.parseBoolean(save.getProperty("hard","false")); }catch(Exception ignored){} }
    void save(){ try{ File d=new File(System.getProperty("user.home"),".pixeladventure"); d.mkdirs(); save.setProperty("unlocked",""+unlocked); save.setProperty("highScore",""+highScore); save.setProperty("sound",""+sound); save.setProperty("hard",""+hard); try(FileOutputStream out=new FileOutputStream(new File(d,"progress.properties"))){save.store(out,"Pixel Adventure save data");} }catch(Exception ignored){} }
    public void actionPerformed(ActionEvent e){ tick++; if(screen==Screen.PLAY) updateGame(); render(); repaint(); }
    void startLevel(int n){ level=n; score=score; lives=3; bossHp=level==3?8:5; camera=0; attackTimer=0; invuln=0; particles.clear(); player=new Player(); buildLevel(); screen=Screen.PLAY; requestFocusInWindow(); }
    void buildLevel(){ platforms.clear(); coins.clear(); enemies.clear(); worldWidth=level==1?1200:level==2?1320:1450;
        platforms.add(new Platform(0,250,worldWidth,50));
        int[][] p1={{130,210,80},{260,180,75},{390,220,90},{540,190,90},{690,160,85},{840,210,100},{1010,180,95}};
        int[][] p2={{110,215,90},{245,180,85},{390,145,90},{540,205,100},{700,165,90},{850,125,100},{1030,195,100},{1190,155,90}};
        int[][] p3={{120,215,90},{250,175,90},{390,135,90},{540,195,100},{700,150,90},{850,115,90},{1010,190,100},{1180,150,100}};
        int[][] arr=level==1?p1:level==2?p2:p3; for(int[] a:arr)platforms.add(new Platform(a[0],a[1],a[2],12));
        for(int i=0;i<14;i++){ int x=100+i*78+(i%3)*10; int y=(i%3==0?190:i%3==1?155:215); coins.add(new Coin(x,y)); }
        int count=level==1?5:level==2?7:6; for(int i=0;i<count;i++)enemies.add(new Enemy(230+i*155,218, i%2==0));
        door=new Rectangle(worldWidth-72,204,26,44);
        if(level==3) enemies.add(new Enemy(worldWidth-260,200,true));
    }
    void updateGame(){ if(player==null)return; if(messageTimer>0)messageTimer--; if(invuln>0)invuln--; if(attackTimer>0)attackTimer--;
        double speed=hard?2.1:2.5; if(left){player.vx=-speed;player.facing=false;} else if(right){player.vx=speed;player.facing=true;} else player.vx*=.72;
        if(jumpRequest && player.onGround){player.vy=-7.3;player.onGround=false;fx(660,70);} jumpRequest=false;
        player.vy+=.34; if(player.vy>7)player.vy=7; player.x+=player.vx; collideX(); player.y+=player.vy; player.onGround=false; collideY();
        if(player.x<0)player.x=0; if(player.y>H+80){ hurt(); player.x=Math.max(20,player.x-80); player.y=180; player.vy=0; }
        if(player.x>worldWidth-35)player.x=worldWidth-35;
        camera=(int)Math.max(0,Math.min(worldWidth-W,player.x-W/2));
        for(Iterator<Coin>it=coins.iterator();it.hasNext();){Coin c=it.next(); if(Math.abs((player.x+9)-c.x)<15&&Math.abs((player.y+10)-c.y)<18){it.remove();score+=10;fx(900,55); for(int i=0;i<5;i++)particles.add(new Particle(c.x,c.y,accent[level-1]));}}
        for(Enemy en:enemies){ if(!en.alive)continue; en.x+=en.dir*(hard?1.15:.8); if(en.x<en.min||en.x>en.max)en.dir*=-1; if(overlap(player.x+2,player.y+2,14,19,en.x,en.y,18,18)){ if(player.vy>1&&player.y+20<en.y+9&&!(level==3&&en==enemies.get(enemies.size()-1))){en.alive=false;player.vy=-5;score+=25;fx(300,90);} else if(invuln==0)hurt(); }
        }
        if(level==3){ Enemy boss=enemies.get(enemies.size()-1); if(boss.alive){boss.x=worldWidth-260+(int)(Math.sin(tick*.025)*35); if(attackTimer>0&&Math.abs(player.x-boss.x)<45&&Math.abs(player.y-boss.y)<35){bossHp--;attackTimer=0;fx(180,120); if(bossHp<=0){boss.alive=false;score+=200;message="BOSS DEFEATED!";messageTimer=100;}} }}
        if(attackTimer>0){for(Enemy en:enemies)if(en.alive&&Math.abs((player.x+ (player.facing?22:-8))-en.x)<25&&Math.abs(player.y-en.y)<28){en.alive=false;score+=25;}}
        for(Iterator<Particle>it=particles.iterator();it.hasNext();){Particle p=it.next();p.x+=p.vx;p.y+=p.vy;p.vy+=.12;p.life--;if(p.life<=0)it.remove();}
        if(player.x>door.x-10&&level!=3 || player.x>door.x-10&&level==3&&!enemies.get(enemies.size()-1).alive){finishLevel();}
        if(score>highScore){highScore=score;save();}
    }
    boolean left,right,jumpRequest;
    void collideX(){for(Platform p:platforms)if(overlap(player.x,player.y,18,22,p.x,p.y,p.w,p.h)){if(player.vx>0)player.x=p.x-18;else if(player.vx<0)player.x=p.x+p.w;player.vx=0;}}
    void collideY(){for(Platform p:platforms)if(overlap(player.x+2,player.y,14,22,p.x,p.y,p.w,p.h)){if(player.vy>0){player.y=p.y-22;player.vy=0;player.onGround=true;}else if(player.vy<0){player.y=p.y+p.h;player.vy=0;}}}
    boolean overlap(double x,double y,double w,double h,double a,double b,double c,double d){return x<a+c&&x+w>a&&y<b+d&&y+h>b;}
    void hurt(){if(invuln>0)return;lives--;invuln=100;player.vy=-4;fx(130,160);message="Ouch! Be careful";messageTimer=55;if(lives<=0){screen=Screen.GAMEOVER;save();}}
    void finishLevel(){unlocked=Math.max(unlocked,Math.min(3,level+1));save();screen=Screen.VICTORY;}
    void fx(int hz,int ms){if(!sound)return; new Thread(()->{try{float rate=22050;byte[] b=new byte[(int)(rate*ms/1000)*2];for(int i=0;i<b.length/2;i++){double env=1.0-(double)i/(b.length/2);short v=(short)(Math.sin(2*Math.PI*hz*i/rate)*5000*env);b[i*2]=(byte)v;b[i*2+1]=(byte)(v>>8);}AudioFormat af=new AudioFormat(rate,16,1,true,false);try(Clip c=AudioSystem.getClip()){c.open(af,b,0,b.length);c.start();Thread.sleep(ms+20);}}catch(Exception ignored){}}).start();}
    void render(){g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_OFF);g.setFont(pixel);
        if(screen==Screen.MENU){drawBackdrop(0);panel(55,32,370,235);center("PIXEL ADVENTURE",85,accent[0],22);center("THE LOST WORLD",103,Color.WHITE,10);drawHero(224,122,0,true);button("START GAME",155,180,170,25,true);button("LEVEL SELECT",155,211,170,22,false);button("SETTINGS",155,238,170,22,false);center("A RETRO PLATFORM QUEST",279,new Color(220,235,220),7);}
        else if(screen==Screen.LEVELS){drawBackdrop(0);panel(65,32,350,235);center("SELECT YOUR WORLD",65,Color.WHITE,15);String[] names={"1  GREEN FOREST","2  CRYSTAL CAVES","3  LAVA CASTLE"};for(int i=0;i<3;i++){int y=105+i*48;button(names[i]+(unlocked<i+1?"  LOCKED":""),120,y,240,30,unlocked>=i+1);}button("BACK",185,250,110,22,false);}
        else if(screen==Screen.SETTINGS){drawBackdrop(0);panel(65,42,350,210);center("GAME SETTINGS",78,Color.WHITE,16);center("SOUND : "+(sound?"ON":"OFF"),130,accent[0],12);center("DIFFICULTY : "+(hard?"HARD":"NORMAL"),175,accent[0],12);button("TOGGLE SOUND",155,145,170,22,false);button("CHANGE DIFFICULTY",155,190,170,22,false);button("BACK",185,222,110,22,false);}
        else if(screen==Screen.PLAY||screen==Screen.PAUSE){drawWorld();if(screen==Screen.PAUSE){panel(130,82,220,130);center("PAUSED",112,Color.WHITE,18);button("RESUME",175,145,130,23,true);button("MAIN MENU",175,177,130,23,false);}}
        else if(screen==Screen.GAMEOVER){drawWorld();panel(100,75,280,150);center("GAME OVER",112,new Color(255,110,100),20);center("SCORE  "+score,145,Color.WHITE,12);button("TRY AGAIN",165,165,150,24,true);button("MAIN MENU",165,196,150,22,false);}
        else if(screen==Screen.VICTORY){drawWorld();panel(85,62,310,175);center(level==3?"YOU SAVED THE LOST WORLD!":"LEVEL COMPLETE!",100,accent[level-1],level==3?12:18);center("SCORE  "+score,137,Color.WHITE,12);button(level<3?"NEXT LEVEL":"PLAY AGAIN",165,160,150,24,true);button("LEVEL SELECT",165,190,150,22,false);}
    }
    void drawBackdrop(int cam){g.setColor(new Color(13,22,38));g.fillRect(0,0,W,H);for(int i=0;i<70;i++){int x=(i*73+tick/4)%W,y=(i*37)%170;g.setColor(new Color(120,150,190,130));g.fillRect(x,y,1,1);}g.setColor(new Color(30,65,80));for(int i=0;i<9;i++){int x=i*70-(tick/12%70);g.fillRect(x,175,45,125);g.fillRect(x+12,145,22,45);} }
    void drawWorld(){int wi=level-1;g.setColor(sky[wi]);g.fillRect(0,0,W,H); // parallax mountains
        for(int i=0;i<9;i++){int x=i*90-(camera/4%90);g.setColor(wi==0?new Color(70,145,155):wi==1?new Color(54,58,105):new Color(116,65,60));Polygon m=new Polygon(new int[]{x-25,x+35,x+90},new int[]{210,95,210},3);g.fillPolygon(m);}
        for(int i=0;i<18;i++){int x=(i*83-camera/2%83);int y=35+(i*29)%85;g.setColor(new Color(255,255,255,70));g.fillRect(x,y,18,3);g.fillRect(x+5,y-3,10,3);}
        for(Platform p:platforms){int x=p.x-camera;if(x+p.w<0||x>W)continue;g.setColor(ground[wi]);g.fillRect(x,p.y,p.w,p.h);g.setColor(wi==0?new Color(120,205,92):wi==1?new Color(89,178,190):new Color(240,111,57));g.fillRect(x,p.y,p.w,4);for(int k=0;k<p.w;k+=12){g.setColor(new Color(0,0,0,25));g.fillRect(x+k,p.y+7,5,2);}}
        if(level==0){}; for(int i=0;i<7;i++){int x=i*190-camera/2%190;drawTree(x,level==1?0:level==2?1:2);}
        for(Coin c:coins){int x=c.x-camera;if(x>-10&&x<W+10)drawCoin(x,c.y);}
        for(Enemy en:enemies)if(en.alive){int x=(int)en.x-camera;if(x>-30&&x<W+30)drawEnemy(x,(int)en.y,en==enemies.get(enemies.size()-1)&&level==3);}
        int dx=door.x-camera;g.setColor(new Color(40,35,50));g.fillRect(dx,door.y,door.width,door.height);g.setColor(accent[wi]);g.fillRect(dx+4,door.y+4,door.width-8,door.height-4);g.setColor(new Color(30,30,45));g.fillRect(dx+9,door.y+13,8,20);g.setColor(Color.YELLOW);g.fillRect(dx+18,door.y+24,3,3);
        if(invuln==0||tick%8<4)drawHero((int)player.x-camera,(int)player.y,tick,player.facing);
        for(Particle p:particles){g.setColor(p.c);g.fillRect((int)p.x-camera,(int)p.y,3,3);}
        hud(); if(messageTimer>0)center(message,75,Color.WHITE,11);
    }
    void drawTree(int x,int type){int y=220;g.setColor(new Color(80,55,38));g.fillRect(x+15,y-45,9,45);g.setColor(type==0?new Color(34,112,63):type==1?new Color(50,85,140):new Color(160,65,43));g.fillRect(x,y-75,38,35);g.fillRect(x-7,y-62,52,20);g.setColor(new Color(110,180,75));g.fillRect(x+8,y-80,16,6);}
    void drawHero(int x,int y,int t,boolean face){int step=(t/7)%2;g.setColor(new Color(35,42,60));g.fillRect(x+4,y+18,12,5);g.setColor(new Color(242,185,135));g.fillRect(x+5,y+1,10,9);g.setColor(new Color(70,45,35));g.fillRect(x+4,y,12,4);g.setColor(new Color(50,105,210));g.fillRect(x+3,y+10,14,10);g.setColor(new Color(240,190,55));g.fillRect(x+2,y+11,3,8);g.setColor(new Color(242,185,135));g.fillRect(x+(face?16:0),y+11,3,7);g.setColor(new Color(35,40,55));g.fillRect(x+4+(step==0?0:2),y+20,5,4);g.fillRect(x+11-(step==0?0:2),y+20,5,4);g.setColor(Color.WHITE);g.fillRect(x+(face?12:6),y+4,2,2);}
    void drawCoin(int x,int y){g.setColor(new Color(120,80,20));g.fillRect(x-5,y-6,11,13);g.setColor(new Color(255,210,45));g.fillRect(x-4,y-6,9,12);g.setColor(new Color(255,245,145));g.fillRect(x-2,y-4,3,8);}
    void drawEnemy(int x,int y,boolean boss){g.setColor(boss?new Color(90,35,55):new Color(65,45,80));g.fillRect(x,y,boss?28:18,boss?25:18);g.setColor(boss?new Color(220,65,75):new Color(150,85,170));g.fillRect(x+2,y+2,boss?24:14,boss?17:12);g.setColor(Color.WHITE);g.fillRect(x+4,y+5,4,4);g.fillRect(x+(boss?18:10),y+5,4,4);g.setColor(Color.BLACK);g.fillRect(x+5,y+6,2,2);g.fillRect(x+(boss?19:11),y+6,2,2);}
    void hud(){g.setColor(new Color(15,22,38,210));g.fillRect(5,5,190,29);g.setColor(Color.WHITE);g.setFont(small);g.drawString("WORLD "+level+"   SCORE "+score,12,17);g.drawString("LIVES "+lives+"   HIGH "+highScore,12,28);if(level==3){g.setColor(Color.BLACK);g.fillRect(340,9,125,12);g.setColor(new Color(220,65,70));g.fillRect(342,11,bossHp*15,8);g.setColor(Color.WHITE);g.drawString("BOSS",342,29);}}
    void panel(int x,int y,int w,int h){g.setColor(new Color(10,18,32,235));g.fillRect(x,y,w,h);g.setColor(new Color(93,181,174));g.drawRect(x,y,w,h);g.setColor(new Color(255,255,255,35));g.drawRect(x+4,y+4,w-8,h-8);}
    void center(String s,int y,Color c,int size){g.setFont(new Font("Monospaced",Font.BOLD,size));g.setColor(new Color(0,0,0,130));g.drawString(s,(W-g.getFontMetrics().stringWidth(s))/2+1,y+1);g.setColor(c);g.drawString(s,(W-g.getFontMetrics().stringWidth(s))/2,y);}
    void button(String s,int x,int y,int w,int h,boolean primary){g.setColor(primary?new Color(42,125,105):new Color(47,63,85));g.fillRect(x,y,w,h);g.setColor(primary?new Color(139,235,176):new Color(120,160,185));g.drawRect(x,y,w,h);g.setFont(small);g.setColor(Color.WHITE);g.drawString(s,x+(w-g.getFontMetrics().stringWidth(s))/2,y+h/2+3);}
    @Override protected void paintComponent(Graphics gg){super.paintComponent(gg);gg.drawImage(frame,0,0,W*SCALE,H*SCALE,null);}
    public void keyPressed(KeyEvent e){int k=e.getKeyCode();if(screen==Screen.PLAY){if(k==KeyEvent.VK_LEFT||k==KeyEvent.VK_A)left=true;if(k==KeyEvent.VK_RIGHT||k==KeyEvent.VK_D)right=true;if(k==KeyEvent.VK_SPACE||k==KeyEvent.VK_UP||k==KeyEvent.VK_W)jumpRequest=true;if(k==KeyEvent.VK_X||k==KeyEvent.VK_CONTROL){attackTimer=12;fx(420,60);}if(k==KeyEvent.VK_P||k==KeyEvent.VK_ESCAPE)screen=Screen.PAUSE;}else if(screen==Screen.PAUSE){if(k==KeyEvent.VK_P||k==KeyEvent.VK_ESCAPE)screen=Screen.PLAY; if(k==KeyEvent.VK_ENTER)screen=Screen.PLAY;}else if(k==KeyEvent.VK_ESCAPE){screen=Screen.MENU;} }
    public void keyReleased(KeyEvent e){int k=e.getKeyCode();if(k==KeyEvent.VK_LEFT||k==KeyEvent.VK_A)left=false;if(k==KeyEvent.VK_RIGHT||k==KeyEvent.VK_D)right=false;}
    public void keyTyped(KeyEvent e){}
    public void mousePressed(MouseEvent e){int x=e.getX()/SCALE,y=e.getY()/SCALE;if(screen==Screen.MENU){if(hit(x,y,155,180,170,25))startLevel(1);else if(hit(x,y,155,211,170,22))screen=Screen.LEVELS;else if(hit(x,y,155,238,170,22))screen=Screen.SETTINGS;}
        else if(screen==Screen.LEVELS){for(int i=0;i<3;i++)if(hit(x,y,120,105+i*48,240,30)&&unlocked>=i+1)startLevel(i+1);if(hit(x,y,185,250,110,22))screen=Screen.MENU;}
        else if(screen==Screen.SETTINGS){if(hit(x,y,155,145,170,22)){sound=!sound;save();}else if(hit(x,y,155,190,170,22)){hard=!hard;save();}else if(hit(x,y,185,222,110,22))screen=Screen.MENU;}
        else if(screen==Screen.PAUSE){if(hit(x,y,175,145,130,23))screen=Screen.PLAY;else if(hit(x,y,175,177,130,23))screen=Screen.MENU;}
        else if(screen==Screen.GAMEOVER){if(hit(x,y,165,165,150,24))startLevel(level);else if(hit(x,y,165,196,150,22))screen=Screen.MENU;}
        else if(screen==Screen.VICTORY){if(hit(x,y,165,160,150,24)){if(level<3)startLevel(level+1);else startLevel(1);}else if(hit(x,y,165,190,150,22))screen=Screen.LEVELS;}}
    boolean hit(int x,int y,int a,int b,int c,int d){return x>=a&&x<=a+c&&y>=b&&y<=b+d;}
    public void mouseClicked(MouseEvent e){} public void mouseReleased(MouseEvent e){} public void mouseEntered(MouseEvent e){} public void mouseExited(MouseEvent e){}
    static class Player{double x=30,y=200,vx,vy;boolean onGround=true,facing=true;}
    static class Platform{int x,y,w,h;Platform(int a,int b,int c,int d){x=a;y=b;w=c;h=d;}}
    static class Coin{int x,y;Coin(int a,int b){x=a;y=b;}}
    static class Enemy{double x,y;int dir=1;double min,max;boolean alive=true;Enemy(double a,double b,boolean strong){x=a;y=b;min=a-45;max=a+45;}}
    static class Particle{double x,y,vx,vy;int life=24;Color c;Particle(double a,double b,Color z){x=a;y=b;c=z;vx=(Math.random()-.5)*2;vy=-Math.random()*2;}}
}
