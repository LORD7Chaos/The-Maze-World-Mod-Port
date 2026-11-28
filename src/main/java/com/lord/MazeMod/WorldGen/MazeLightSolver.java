package com.lord.MazeMod.WorldGen;

import java.util.Arrays;

/** Pure, bounded light propagation over a rectangular block snapshot. */
public final class MazeLightSolver {
    private final int width, depth, height, plane, count;
    private final byte[] opacity, emission;
    public final byte[] sky, block;

    public MazeLightSolver(int width, int depth, int height) {
        this.width=width; this.depth=depth; this.height=height;
        plane=width*depth; count=plane*height;
        opacity=new byte[count]; emission=new byte[count];
        sky=new byte[count]; block=new byte[count];
    }
    public int index(int x,int y,int z){return y*plane+z*width+x;}
    public void set(int x,int y,int z,int op,int em){
        int i=index(x,y,z);
        opacity[i]=(byte)Math.max(0,Math.min(15,op));
        emission[i]=(byte)Math.max(0,Math.min(15,em));
    }
    public void solve(){
        Arrays.fill(sky,(byte)0);
        System.arraycopy(emission,0,block,0,count);
        for(int z=0;z<depth;z++)for(int x=0;x<width;x++){
            int light=15;
            for(int y=height-1;y>=0;y--){
                int i=index(x,y,z), op=opacity[i];
                if(op!=0||light<15)light=Math.max(0,light-Math.max(1,op));
                sky[i]=(byte)light;
                if(light==0)break;
            }
        }
        propagate(sky,false); propagate(block,true);
    }
    private void propagate(byte[] light,boolean artificial){
        Buckets buckets=new Buckets();
        for(int i=0;i<count;i++)if(light[i]>1)buckets.add(light[i],i);
        for(int level=15;level>1;level--){
            while(buckets.size[level]>0){
                int i=buckets.data[level][--buckets.size[level]];
                if(light[i]!=level)continue;
                int x=i%width,z=(i/width)%depth,y=i/plane;
                if(x>0)spread(light,buckets,artificial,i-1,level);
                if(x+1<width)spread(light,buckets,artificial,i+1,level);
                if(z>0)spread(light,buckets,artificial,i-width,level);
                if(z+1<depth)spread(light,buckets,artificial,i+width,level);
                if(y>0)spread(light,buckets,artificial,i-plane,level);
                if(y+1<height)spread(light,buckets,artificial,i+plane,level);
            }
        }
    }
    private void spread(byte[] light,Buckets buckets,boolean artificial,int i,int from){
        int op=opacity[i];
        if(artificial&&op>=15&&emission[i]>0)op=1;
        int next=from-Math.max(1,op);
        if(next>light[i]){light[i]=(byte)next;if(next>1)buckets.add(next,i);}
    }
    private static final class Buckets {
        final int[][] data=new int[16][];
        final int[] size=new int[16];
        void add(int level,int i){
            int n=size[level];
            if(data[level]==null)data[level]=new int[256];
            else if(n==data[level].length)data[level]=Arrays.copyOf(data[level],n*2);
            data[level][n]=i;size[level]=n+1;
        }
    }
}
