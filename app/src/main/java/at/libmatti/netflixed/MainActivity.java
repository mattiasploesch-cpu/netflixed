package at.libmatti.netflixed;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView label = findViewById(R.id.label);
        label.setText(VersionUtil.getLabel());

        TextView version = findViewById(R.id.version);
        version.setText("Version " + BuildConfig.VERSION_NAME);

        TextView source = findViewById(R.id.source);
        source.setText(BuildConfig.SOURCE_URL);
    }
}
