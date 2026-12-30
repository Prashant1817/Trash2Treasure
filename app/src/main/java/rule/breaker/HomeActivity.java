package rule.breaker;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager.widget.ViewPager;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import rule.breaker.rto.ComplaintsActivity;

public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    UserSession userSession;
    ViewPager viewPager;
    TextView[] dots;
    LinearLayout layout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        viewPager = findViewById(R.id.offer_slidder);
        layout = findViewById(R.id.dots_container);

        Toolbar toolbar = findViewById(R.id.toolbar);
        List imgs = new ArrayList<>();
        imgs.add("slide1");
        imgs.add("slide2");
        imgs.add("slide3");
        imgs.add("slide4");

        flipOfferImage(imgs);

        findViewById(R.id.crd_flat_tier).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getApplicationContext(), WalletActivity.class));
            }
        });


        findViewById(R.id.crd_accident_twoning).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getApplicationContext(), ProfileActivity.class));
            }
        });

        findViewById(R.id.crd_about_us).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getApplicationContext(), FaqActivity.class));
            }
        });

        findViewById(R.id.crd_log_out).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                userSession.removeUser();
                finish();
                startActivity(new Intent(getApplicationContext(), LoginActivity.class));
            }
        });


        toolbar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == R.id.profile) {
                    startActivity(new Intent(getApplicationContext(), ProfileActivity.class));
                } else if (item.getItemId() == R.id.wallet) {
                    startActivity(new Intent(getApplicationContext(), WalletActivity.class));
                } else if (item.getItemId() == R.id.faq) {
                    finish();
                    startActivity(new Intent(getApplicationContext(), FaqActivity.class));
                } else if (item.getItemId() == R.id.logout) {
                    userSession.removeUser();
                    finish();
                    startActivity(new Intent(getApplicationContext(), LoginActivity.class));
                }
                return false;
            }
        });

//        setSupportActionBar(toolbar);
//        getSupportActionBar().setDisplayShowTitleEnabled(false);
//        getSupportActionBar().setElevation(0);


        // Drawable menu setting
        DrawerLayout drawerLayout = findViewById(R.id.drawer);
        ActionBarDrawerToggle drawerToggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.open_drawer, R.string.close_drawer);
        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.getDrawerArrowDrawable().setColor(getResources().getColor(R.color.white));
        drawerToggle.syncState();

        //Navigation View
        NavigationView navigationView = findViewById(R.id.navigation_view);
        navigationView.setNavigationItemSelectedListener(this);

        userSession = new UserSession(getApplicationContext());

//        ((TextView) findViewById(R.id.txtName)).setText(userSession.getName());


        findViewById(R.id.crd_fir).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                startActivity(new Intent(getApplicationContext(), UploadWasteActivity.class));
            }
        });


        findViewById(R.id.crd_traffic).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), ComplaintsActivity.class);
                intent.putExtra("status", "Completed");
                intent.putExtra("complaint", "Waste Pickup");
                intent.putExtra("role", "user");

                startActivity(intent);
            }

        });

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menus, menu);
        ((TextView) findViewById(R.id.headName)).setText(userSession.getName());
        return super.onCreateOptionsMenu(menu);
    }


    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {

        if (item.getItemId() == R.id.profile) {
            startActivity(new Intent(getApplicationContext(), ProfileActivity.class));
        } else if (item.getItemId() == R.id.wallet) {
            startActivity(new Intent(getApplicationContext(), WalletActivity.class));
        } else if (item.getItemId() == R.id.faq) {
            startActivity(new Intent(getApplicationContext(), FaqActivity.class));
        } else if (item.getItemId() == R.id.logout) {
            userSession.removeUser();
            finish();
            startActivity(new Intent(getApplicationContext(), LoginActivity.class));
        }
        return false;
    }

    // Offer slider
    public void flipOfferImage(List<Integer> useRawFolderImgs) {

        showOffersImages(useRawFolderImgs);
    }


    private void setIndicators() {

        for (int i = 0; i < dots.length; i++) {
            try {
                dots[i] = new TextView(getApplicationContext());
                dots[i].setText(Html.fromHtml("&#9679;"));
                dots[i].setTextSize(18);
                layout.addView(dots[i]);
            } catch (Exception e) {
                break;
            }
        }


    }

    public void showOffersImages(List showImages) {

        dots = new TextView[showImages.size()];

        HomeOffersAdapter myAdapter = new HomeOffersAdapter(showImages, getApplicationContext(), null);
        viewPager.setAdapter(myAdapter);

        setIndicators();

        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                selectedDots(position);
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });


        Handler handler = new Handler();
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        int i = viewPager.getCurrentItem();

                        if (i == showImages.size() - 1) {
                            i = 0;
                            viewPager.setCurrentItem(i, true);

                        } else {
                            i++;
                            viewPager.setCurrentItem(i, true);
                        }
                    }
                });
            }
        }, 3000, 3000);

    }

    private void selectedDots(int position) {

        for (int i = 0; i < dots.length; i++) {
            try {
                if (i == position) {
                    dots[i].setTextColor(getResources().getColor(R.color.darkGreen));
                } else {
                    dots[i].setTextColor(getResources().getColor(R.color.white));
                }
            } catch (Exception e) {
                break;
            }
        }
    }

}