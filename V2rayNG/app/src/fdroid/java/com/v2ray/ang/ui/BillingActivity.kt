package com.v2ray.ang.ui

import android.os.Bundle
import android.widget.Toast
import com.v2ray.ang.R
import com.v2ray.ang.databinding.ActivityBillingBinding

class BillingActivity : BaseActivity() {

    private lateinit var binding: ActivityBillingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBillingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = getString(R.string.title_billing)

        val msg = getString(R.string.billing_not_available)
        binding.monthlyButton.setOnClickListener { Toast.makeText(this, msg, Toast.LENGTH_LONG).show() }
        binding.yearlyButton.setOnClickListener { Toast.makeText(this, msg, Toast.LENGTH_LONG).show() }
    }
}
