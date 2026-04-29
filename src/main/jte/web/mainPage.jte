@param org.example.UIState state

<?xml version="1.0" encoding="UTF-8"?>
<doc xmlns="https://hyperview.org/hyperview">
    <screen>
        <styles>
            <style id="body" flex="1" backgroundColor="#f5f5f5"/>
            <style id="todoapp" margin="16" backgroundColor="#ffffff" borderColor="#dddddd" borderWidth="1"/>
            <style id="header" padding="16" alignItems="center"/>
            <style id="title" fontSize="48" color="#b83f45" fontWeight="200" textAlign="center" marginBottom="12"/>
            <style id="form" flexDirection="row" alignItems="center"/>
            <style id="new-todo" flex="1" fontSize="18" padding="12" borderColor="#dddddd" borderWidth="1"/>
            <style id="add-button" paddingHorizontal="14" paddingVertical="12" backgroundColor="#b83f45" marginLeft="8"/>
            <style id="add-button-text" color="#ffffff" fontWeight="bold"/>
            <style id="todo-list"/>
            <style id="todo-item" flexDirection="row" alignItems="center" padding="12" borderBottomWidth="1" borderBottomColor="#ededed"/>
            <style id="toggle" width="36" height="36" alignItems="center" justifyContent="center"/>
            <style id="toggle-text" fontSize="22" color="#bddad5"/>
            <style id="toggle-text-completed" fontSize="22" color="#5dc2af"/>
            <style id="todo-label" flex="1" paddingHorizontal="8"/>
            <style id="todo-text" fontSize="18" color="#484848"/>
            <style id="todo-text-completed" fontSize="18" color="#949494" textDecorationLine="line-through"/>
            <style id="destroy" width="36" height="36" alignItems="center" justifyContent="center"/>
            <style id="destroy-text" fontSize="22" color="#cc9a9a"/>
            <style id="todo-editing" padding="8"/>
            <style id="edit-input" fontSize="18" padding="12" borderColor="#999999" borderWidth="1"/>
            <style id="footer" flexDirection="row" justifyContent="space-between" alignItems="center" padding="12" borderTopWidth="1" borderTopColor="#e6e6e6"/>
            <style id="todo-count" fontSize="13" color="#777777"/>
            <style id="filters" flexDirection="row"/>
            <style id="filter" paddingHorizontal="8" paddingVertical="4" marginHorizontal="2" borderWidth="1" borderColor="transparent" borderRadius="4"/>
            <style id="filter-selected" paddingHorizontal="8" paddingVertical="4" marginHorizontal="2" borderWidth="1" borderColor="#b83f45" borderRadius="4"/>
            <style id="filter-text" fontSize="13" color="#777777"/>
            <style id="clear-completed-text" fontSize="13" color="#777777" textDecorationLine="underline"/>
        </styles>
        <body style="body">
            @template.app(state = state)
        </body>
    </screen>
</doc>
