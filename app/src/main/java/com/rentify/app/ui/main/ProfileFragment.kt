package com.rentify.app.ui.main

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.rentify.app.R
import com.rentify.app.databinding.FragmentProfileBinding
import com.rentify.app.databinding.RowMenuBinding
import com.rentify.app.model.RentalStatus
import com.rentify.app.ui.auth.LoginActivity
import com.rentify.app.ui.items.FavoritesActivity
import com.rentify.app.ui.items.ItemsViewModel
import com.rentify.app.ui.items.MyItemsActivity
import com.rentify.app.ui.rental.RentalsViewModel
import com.rentify.app.util.UiState

class ProfileFragment : Fragment() {
    private var _b: FragmentProfileBinding? = null
    private val b get() = _b!!
    private val itemsVm: ItemsViewModel by viewModels()
    private val rentalsVm: RentalsViewModel by activityViewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentProfileBinding.inflate(i, c, false)
        bindUser()

        // Akun
        row(b.groupAccount, R.drawable.ic_person, R.string.edit_profile) { editProfile() }
        row(b.groupAccount, R.drawable.ic_lock, R.string.change_password) { resetPassword() }
        // Aktivitas
        row(b.groupActivity, R.drawable.ic_box, R.string.my_items) { startActivity(Intent(requireContext(), MyItemsActivity::class.java)) }
        row(b.groupActivity, R.drawable.ic_heart, R.string.favorites) { startActivity(Intent(requireContext(), FavoritesActivity::class.java)) }
        row(b.groupActivity, R.drawable.ic_history, R.string.history) { (activity as? MainActivity)?.openRentals(0) }
        val orders = row(b.groupActivity, R.drawable.ic_inbox, R.string.orders) { (activity as? MainActivity)?.openRentals(1) }
        // Pengaturan
        val prefs = requireContext().getSharedPreferences("settings", Context.MODE_PRIVATE)
        val reminder = row(b.groupSettings, R.drawable.ic_bell, R.string.reminders) {}
        reminder.ivChevron.visibility = View.GONE
        reminder.switchRow.visibility = View.VISIBLE
        reminder.switchRow.isChecked = prefs.getBoolean("reminders", true)
        reminder.switchRow.setOnCheckedChangeListener { _, on -> prefs.edit().putBoolean("reminders", on).apply() }
        reminder.root.setOnClickListener { reminder.switchRow.toggle() }
        row(b.groupSettings, R.drawable.ic_help, R.string.help) { showHelp() }
        row(b.groupSettings, R.drawable.ic_info, R.string.about) { showAbout() }
        b.btnLogout.setOnClickListener { confirmLogout() }

        // Statistik hidup dari data
        val uid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
        itemsVm.state.observe(viewLifecycleOwner) { st ->
            if (st is UiState.Success) b.tvStatItems.text = st.data.count { it.ownerId == uid }.toString()
        }
        rentalsVm.asRenter.observe(viewLifecycleOwner) { st ->
            if (st is UiState.Success) b.tvStatRentals.text = st.data.size.toString()
        }
        rentalsVm.asOwner.observe(viewLifecycleOwner) { st ->
            if (st is UiState.Success) {
                b.tvStatOrders.text = st.data.size.toString()
                val pending = st.data.count { it.status == RentalStatus.PENDING }
                orders.tvBadge.visibility = if (pending > 0) View.VISIBLE else View.GONE
                orders.tvBadge.text = pending.toString()
            }
        }
        return b.root
    }

    private fun row(parent: LinearLayout, icon: Int, title: Int, onClick: () -> Unit): RowMenuBinding {
        val r = RowMenuBinding.inflate(layoutInflater, parent, false)
        r.ivIcon.setImageResource(icon)
        r.tvTitle.setText(title)
        r.root.setOnClickListener { onClick() }
        parent.addView(r.root)
        return r
    }

    private fun bindUser() {
        val user = FirebaseAuth.getInstance().currentUser
        val name = user?.displayName.orEmpty()
        b.tvName.text = name
        b.tvEmail.text = user?.email.orEmpty()
        b.tvInitial.text = name.take(1).uppercase()
    }

    private fun snack(res: Int) { _b?.root?.let { Snackbar.make(it, res, Snackbar.LENGTH_SHORT).show() } }

    private fun editProfile() {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val dp = resources.displayMetrics.density
        val input = TextInputEditText(requireContext()).apply { setText(user.displayName.orEmpty()); setHint(R.string.hint_name); maxLines = 1 }
        val box = FrameLayout(requireContext()).apply { setPadding((24 * dp).toInt(), (8 * dp).toInt(), (24 * dp).toInt(), 0); addView(input) }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.edit_profile).setView(box)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.save) { _, _ ->
                val n = input.text.toString().trim()
                if (n.isEmpty()) return@setPositiveButton
                user.updateProfile(userProfileChangeRequest { displayName = n })
                    .addOnSuccessListener {
                        FirebaseFirestore.getInstance().collection("users").document(user.uid).set(mapOf("name" to n), SetOptions.merge())
                        _b?.let { bindUser() }
                        snack(R.string.profile_saved)
                    }
                    .addOnFailureListener { snack(R.string.err_profile) }
            }.show()
    }

    private fun resetPassword() {
        val email = FirebaseAuth.getInstance().currentUser?.email ?: return
        FirebaseAuth.getInstance().sendPasswordResetEmail(email)
            .addOnCompleteListener { snack(if (it.isSuccessful) R.string.reset_sent else R.string.err_reset) }
    }

    private fun showHelp() {
        MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.help_title).setMessage(R.string.help_text)
            .setPositiveButton(android.R.string.ok, null).show()
    }

    private fun showAbout() {
        val ctx = requireContext()
        val version = try { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName } catch (e: Exception) { "1.0" }
        MaterialAlertDialogBuilder(ctx).setTitle(R.string.about_title).setMessage(getString(R.string.about_text, version))
            .setPositiveButton(android.R.string.ok, null).show()
    }

    private fun confirmLogout() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.logout_title).setMessage(R.string.logout_message)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.logout) { _, _ ->
                FirebaseAuth.getInstance().signOut()
                startActivity(Intent(requireContext(), LoginActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            }.show()
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
