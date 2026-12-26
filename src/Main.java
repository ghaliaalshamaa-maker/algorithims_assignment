import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static double space(int x1, int x2, int y1, int y2)
    {
        return Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));

    }
    //للطلب الاول تاني قسم
    public static resultForDivideAndConquer nearestCenter(int cityNumber,int center1,int center2,int [] xcities,int []ycities,int []xcenter,int[] ycenter){
        if(center1==center2) return new resultForDivideAndConquer(center1 ,space(xcities[cityNumber],xcenter[center1],ycities[cityNumber],ycenter[center1]));
        int mid=(center1+center2)/2;
        resultForDivideAndConquer first=nearestCenter( cityNumber, center1, mid, xcities, ycities, xcenter, ycenter);
        resultForDivideAndConquer second =nearestCenter( cityNumber, mid + 1, center2, xcities, ycities, xcenter, ycenter);
        if(first.distance<=second.distance)return first;
        else return second;
    }
    //للطلب التاني
    public static void shortestPath(int center,int current,int count, double currentDistance, int[] cities, boolean[] visited, int[] path, int[] bestPath, double[] minDistance, int[] xcities, int[] ycities, int[] xcenters, int[] ycenters){
        // Branch and Bound مشان قلل التعقيد)(اذا المسافة يلي وصلتلا اكبر من اصغر مسافة عندي مافي داعي كمل)
        if (currentDistance >= minDistance[0]) {
            return;
        }
        if(count==cities.length) {
            double total = currentDistance + space(xcities[cities[current]], xcenters[center], ycities[cities[current]], ycenters[center]);
            if (total < minDistance[0]) {
                minDistance[0] = total;
                for (int i = 0; i < cities.length; i++) {
                    bestPath[i] = path[i];
                }
            }
            return;
        }
            for (int i = 0; i <cities.length ; i++) {
                if(!visited[i]) {
                    double d;
                    if(count==0){
                        d=space(xcenters[center],xcities[cities[i]],ycenters[center],ycities[cities[i]]);
                    }
                    else{
                        d = space(xcities[cities[current]], xcities[cities[i]], ycities[cities[current]], ycities[cities[i]]);
                    }
                    visited[i]=true;
                    path[count]=i;
                    shortestPath(center,i,count+1,currentDistance+d,cities,visited, path, bestPath, minDistance, xcities, ycities, xcenters, ycenters);
                    visited[i]=false;
                }

            }
        }
    }
    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.print("Enter number of cities and villages: ");
        int nCities = input.nextInt();

        System.out.print("Enter number of aid centers: ");
        int nCenters = input.nextInt();

        int[]xcities = new int[nCities];
        int[]ycities = new int[nCities];
//هون خليت المدن المدمرة مع المدن مو منفصلة لحالها
        System.out.println("Cities and Villages Coordinates ---");
        int[]xDistroyrdcities = new int[nCities];
        int[]yDistroyrdcities = new int[nCities];
        int nRequest=0;
        boolean [] destroyed=new boolean[nCities];
        for (int i = 0; i < nCities; i++) {
            System.out.println("City " + (i + 1) + ":");

            System.out.print("Enter X coordinate: ");
            xcities[i] = input.nextInt();

            System.out.print("Enter Y coordinate: ");
            ycities[i]= input.nextInt();
            System.out.println("is this city distroyed (y/n)?");
            String p=input.next();
            if(p.equalsIgnoreCase("y")) {
                destroyed[i]=true;
                xDistroyrdcities[i]=xcities[i];
                yDistroyrdcities[i]=ycities[i];
                nRequest++;
            }
        }
        int[]xcenters = new int[nCenters];
        int[]ycenters = new int[nCenters];
        System.out.println("\n--- Aid Centers Information ---");
        for (int i = 0; i < nCenters; i++) {
            System.out.println("Aid Center " + (i + 1) + ":");
            System.out.print("Enter X coordinate: ");
            xcenters[i]= input.nextInt();
            System.out.print("Enter Y coordinate: ");
            ycenters[i]= input.nextInt();
        }
        System.out.println("Choose Number : /n 1 for  ");
        input.close();
        int total = (int)Math.pow(nCenters, nCities);
        int [] best=new int[nCities];
        double bestCost=10000000;
        int [] a=new int[nCities];
        for (int mask = 0; mask < total; mask++) {
            int temp=mask;
            for (int i = 0;i<nCities; i++) {
                a[i]=temp%nCenters;
                temp/=nCenters;
            }
            double cost=0;
            for (int i = 0; i < nCities; i++) {
                int center =a[i];
                cost+= Main.space(xcities[i],xcenters[center],ycities[i],ycenters[center]);}
            if(cost<bestCost){
                bestCost=cost;
                for (int j = 0; j < nCities; j++) {
                    best[j]=a[j];
                }
            }
        }
        System.out.println("Best assignment according to brute force:");
        for (int i = 0; i <nCities; i++) {
            int center=best[i];
            double d= Main.space(xcities[i], xcenters[center],ycities[i],ycenters[center]);
            System.out.println( "City " + (i+1)  + " -> Center " +(center + 1 )+ " | Distance = " + d);

        }
        //هي المصفوفة مشان حدد كل قرية لانو مركز تابعة (بتساعدني للطلب يلي بعدو)
        int[] assignedCenter = new int[nCities];
        System.out.println("Best assignment according to divide and conquer:");
        for (int i = 0; i < nCities; i++) {
            resultForDivideAndConquer answer= Main.nearestCenter(i,0,nCenters-1,xcities,ycities,xcenters,ycenters);
            assignedCenter[i] = answer.centerNumber;
            System.out.println(
                    "City " + (i + 1) + " -> Center " + (answer.centerNumber + 1) + " | Distance = " + answer.distance);

        }
        // حل تاني طلب
        for (int i = 0; i < nCenters; i++) {
            int count = 0;
            for (int j = 0; j < nCities; j++) {
                if (assignedCenter[j] == i && destroyed[j]) {
                    count++;
                }
            }
            int []cities=new int[count];
            int index=0;
            for(int k=0;k<nCities;k++){
                if(assignedCenter[k]==i&&destroyed[k])
                {
                    cities[index]=k;
                    index++;
                }
            }
            System.out.println("Shortest path for Center " + (i + 1));
            if (count == 0) {
                System.out.println("No affected areas.");
                continue;
            }
            boolean[] visited = new boolean[count];
            int[] path = new int[count];
            int[] bestPath = new int[count];
            double[] minDistance = {Double.MAX_VALUE};

            Main.shortestPath(i, -1, 0, 0, cities, visited, path, bestPath, minDistance, xcities, ycities, xcenters, ycenters);
            System.out.print("Center " + (i + 1));
            for (int m = 0; m < count; m++) {
                System.out.print(" -> City " + (cities[bestPath[m]] + 1));
            }
            System.out.println(" -> Center " + (i + 1));
            System.out.println("Minimum Distance = " + minDistance[0]);
        }
    }




