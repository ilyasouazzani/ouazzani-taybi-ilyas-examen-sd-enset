import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './style.css';

async function api(path, method = 'GET', body) {
  const response = await fetch('/api/' + path, {
    method,
    headers: body ? { 'Content-Type': 'application/json' } : undefined,
    body: body ? JSON.stringify(body) : undefined
  });
  if (!response.ok) {
    const result = await response.json().catch(() => ({}));
    throw new Error(result.message || 'Requête refusée (' + response.status + ').');
  }
  return response.status === 204 ? undefined : response.json();
}

const currency = new Intl.NumberFormat('fr-MA', { style: 'currency', currency: 'MAD' });
const screens = ['Bénéficiaires', 'Virements', 'Assistant'];

function App() {
  const [screen, setScreen] = useState(screens[0]);
  const [beneficiaries, setBeneficiaries] = useState([]);
  const [transfers, setTransfers] = useState([]);
  const [feedback, setFeedback] = useState('');
  const [failed, setFailed] = useState(false);
  const [answer, setAnswer] = useState('');
  const [busy, setBusy] = useState(false);

  async function refresh() {
    const [beneficiaryList, transferList] = await Promise.all([api('beneficiaires'), api('virements')]);
    setBeneficiaries(beneficiaryList);
    setTransfers(transferList);
    return { beneficiaryList, transferList };
  }

  useEffect(() => {
    refresh().catch(error => {
      setFailed(true);
      setFeedback(error.message);
    });
  }, []);

  async function perform(action) {
    setBusy(true);
    setFailed(false);
    setFeedback('');
    try {
      await action();
    } catch (error) {
      setFailed(true);
      setFeedback(error.message);
    } finally {
      setBusy(false);
    }
  }

  async function waitForProjection(check) {
    for (let attempt = 0; attempt < 20; attempt++) {
      if (check(await refresh())) return;
      await new Promise(resolve => setTimeout(resolve, 250));
    }
    setFeedback('Commande acceptée. La projection se met à jour. Actualisez la liste dans un instant.');
  }

  function create(event, path) {
    event.preventDefault();
    const form = event.currentTarget;
    const body = Object.fromEntries(new FormData(form));
    if (path === 'virements') body.amount = Number(body.amount);
    perform(async () => {
      const { id } = await api(path, 'POST', body);
      form.reset();
      setFeedback('Création acceptée.');
      await waitForProjection(({ beneficiaryList, transferList }) =>
        (path === 'virements' ? transferList : beneficiaryList).some(item => item.id === id));
    });
  }

  function update(id, state) {
    perform(async () => {
      await api('virements/' + id + '/etat', 'PATCH', { state });
      setFeedback('Changement d’état accepté.');
      await waitForProjection(({ transferList }) => transferList.some(item => item.id === id && item.state === state));
    });
  }

  function ask(event) {
    event.preventDefault();
    const message = new FormData(event.currentTarget).get('message');
    perform(async () => {
      setAnswer('');
      setAnswer((await api('chat', 'POST', { message })).answer);
    });
  }

  return <main>
    <header><h1>Virements bancaires</h1></header>
    <nav aria-label="Navigation principale">
      {screens.map(name => <button key={name} type="button" aria-pressed={screen === name}
        onClick={() => { setScreen(name); setFeedback(''); }}>{name}</button>)}
    </nav>
    {feedback && <p role={failed ? 'alert' : 'status'} className={failed ? 'error' : 'notice'}>{feedback}</p>}
    {screen === 'Bénéficiaires' && <section>
      <h2>Ajouter un bénéficiaire</h2>
      <form onSubmit={event => create(event, 'beneficiaires')}>
        <label>Nom<input name="name" maxLength="120" required /></label>
        <label>Prénom<input name="firstName" maxLength="120" required /></label>
        <label>RIB<input name="rib" inputMode="numeric" pattern="[0-9]{24}" required /></label>
        <label>Type de personne<select name="personType"><option>PHYSIQUE</option><option>MORALE</option></select></label>
        <button disabled={busy}>Ajouter</button>
      </form>
      <h2>Bénéficiaires enregistrés</h2>
      <div className="table"><table>
        <thead><tr><th>Nom</th><th>Prénom</th><th>RIB</th><th>Type</th></tr></thead>
        <tbody>{beneficiaries.map(item => <tr key={item.id}>
          <td>{item.name}</td><td>{item.firstName}</td><td>{item.rib}</td><td>{item.personType}</td>
        </tr>)}</tbody>
      </table></div>
      {!beneficiaries.length && <p>Aucun bénéficiaire à afficher.</p>}
    </section>}
    {screen === 'Virements' && <section>
      <h2>Créer un virement</h2>
      <form onSubmit={event => create(event, 'virements')}>
        <label>Bénéficiaire<select name="beneficiaryId" required defaultValue="">
          <option value="" disabled>Sélectionner</option>
          {beneficiaries.map(item => <option key={item.id} value={item.id}>{item.firstName} {item.name}</option>)}
        </select></label>
        <label>RIB débité<input name="debitRib" inputMode="numeric" pattern="[0-9]{24}" required /></label>
        <label>Montant en DH<input name="amount" type="number" step="0.01" min="100.01" required /></label>
        <label>Description<input name="description" maxLength="255" required /></label>
        <label>Type<select name="type"><option>NORMAL</option><option>INSTANTANE</option></select></label>
        <button disabled={busy || !beneficiaries.length}>Créer le virement</button>
      </form>
      <h2>Virements enregistrés</h2>
      <div className="table"><table>
        <thead><tr><th>Description</th><th>Montant</th><th>État</th><th>Actions</th></tr></thead>
        <tbody>{transfers.map(item => <tr key={item.id}>
          <td>{item.description}</td><td>{currency.format(item.amount)}</td><td>{item.state}</td>
          <td>{item.state === 'PENDING' && <div className="actions">
            {Object.entries({ EXECUTED: 'Exécuter', REJECTED: 'Rejeter', CANCELED: 'Annuler' }).map(([state, label]) =>
              <button type="button" key={state} disabled={busy} onClick={() => update(item.id, state)}>{label}</button>)}
          </div>}</td>
        </tr>)}</tbody>
      </table></div>
      {!transfers.length && <p>Aucun virement à afficher.</p>}
    </section>}
    {screen === 'Assistant' && <section>
      <h2>Assistant bancaire</h2>
      <form className="chat" onSubmit={ask}>
        <label>Votre question<textarea name="message" rows="3" maxLength="1000" required /></label>
        <button disabled={busy}>{busy ? 'Réponse en cours…' : 'Envoyer'}</button>
      </form>
      {answer && <p className="answer" role="status">{answer}</p>}
    </section>}
    {screen !== 'Assistant' && <button className="refresh" disabled={busy}
      onClick={() => perform(refresh)}>Actualiser la liste</button>}
  </main>;
}

createRoot(document.getElementById('root')).render(<App />);
