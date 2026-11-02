@param org.example.UIState state

<doc xmlns="https://hyperview.org/hyperview">
    <screen id="todos">
        <styles>
            <style id="Body" flex="1" backgroundColor="#f5f5f5" padding="20" />
            <style id="Heading" fontSize="48" color="#b83f45" textAlign="center" marginBottom="20" />
            <style id="Card" backgroundColor="#ffffff" padding="16" borderRadius="8" />
            <style id="Input" fontSize="18" padding="12" borderWidth="1" borderColor="#dddddd" borderRadius="4" />
            <style id="Row" flexDirection="row" alignItems="center" marginTop="12" />
            <style id="TodoText" flex="1" fontSize="18" color="#333333" padding="12" />
            <style id="Completed" textDecorationLine="line-through" color="#777777" />
            <style id="Action" fontSize="16" color="#b83f45" padding="12" />
            <style id="Toggle" fontSize="24" color="#46876c" padding="8" />
            <style id="Count" fontSize="14" color="#666666" marginTop="20" />
            <style id="Filters" flexDirection="row" flexWrap="wrap" marginTop="8" />
            <style id="Selected" fontWeight="bold" textDecorationLine="underline" />
        </styles>
        <body style="Body" scroll="true">
            @template.app.app(state = state)
        </body>
    </screen>
</doc>
